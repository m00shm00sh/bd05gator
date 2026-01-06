import process from 'node:process'
import { drizzle } from 'drizzle-orm/postgres-js'
import { and, desc, eq, sql } from 'drizzle-orm'
import postgres from 'postgres'

import * as schema from './schema/01'
import { users, feeds, feedFollows, posts } from './schema/01'
import type { Item } from './rss'

import type { Config } from './config'

export const db = (c: Config) => /* [DrizzleDatabase, onShutdown: () => void] */ {
	const conn = postgres(c.dbUrl)
	const d = drizzle(conn, { schema })
	// register and save cleanups because the connection is not a global
	process.on("SIGINT", conn.end)
	process.on("SIGTERM", conn.end)
	return [d, () => conn.end()]
}

export type UserQueries = {
	createUser: (name: string) => Promise<string>
	findUserByName: (name: string) => Promise<string | undefined>
	getAllUsers: () => Promise<string[]>
	deleteUsers: () => Promise<void>	
}

export const userQueriesWithDb = (db_: ReturnType<typeof db>): UserQueries => ({
	createUser: async (name: string) => {
		const [result] = await db_[0].insert(users)
			.values({name: name})
			.returning({id: users.id})
		return result.id
	},
	findUserByName: async (name: string) => {
		const result = await db_[0].select({id: users.id})
			.from(users)
			.where(eq(users.name, name))
		if (result.length < 1)
			return undefined
		return result[0].id
	},
	getAllUsers: async () => {
		const result = await db_[0].select({name: users.name})
			.from(users)
		return result.map((e: object & {name: string}) => e.name)
	},
	deleteUsers: async () => await db_[0].delete(users),
})

export type FeedEntry = {
	name: string
	url: string
	userId: string
}

export type FeedQueries = {
	addFeed: (e: FeedEntry) => Promise<void>
	listFeeds: () => Promise<FeedEntry[]>
	findIdForUrl: (url: string) => Promise<string>
	getNextFeedToFetch: () => Promise<{url: string, id: string}>
	markFeedFetched: (url: string) => Promise<void>
}

export const feedQueriesWithDb = (db_: ReturnType<typeof db>): FeedQueries => ({
	addFeed: async ({name, url, userId}: FeedEntry) => {
		await db_[0].insert(feeds)
			.values({name, url, userId})
	},
	listFeeds: async () =>
		await db_[0].select({name: feeds.name, url: feeds.url, userId: users.name})
			.from(feeds)
			.innerJoin(users, eq(feeds.userId, users.id)),
	findIdForUrl: async (url: string) => {
		const rows = await db_[0].select({id: feeds.id})
			.from(feeds)
			.where(eq(feeds.url, url))
		if (rows.length != 1)
			throw Error('no match')
		return rows[0].id
	},
	getNextFeedToFetch: async () => {
		const row = await db_[0].select({url: feeds.url, id: feeds.id})
			.from(feeds).orderBy(sql`${feeds.url} ASC NULLS FIRST`)
			.limit(1)
		return row[0]
	},
	markFeedFetched: async (url: string) => {
		await db_[0].update(feeds)
			.set({ lastFetchedAt: sql`NOW()` })
			.where(eq(feeds.url, url))
	}
})

export type FeedFollowQueries = {
	addFeedFollow: (userId: string, feedId: string) => Promise<void>
	deleteFeedFollow: (userId: string, url: string) => Promise<void>
	listFollowsForUser: (userId: string) => Promise<string[]>
}

export const feedFollowQueriesWithDb = (db_: ReturnType<typeof db>): FeedFollowQueries => ({
	addFeedFollow: async (userId: string, url: string) => {
		const r = await db_[0].execute(sql`
			INSERT INTO ${feedFollows} (feed_id, user_id)
			SELECT ${feeds.id}, ${userId} from ${feeds}
			WHERE ${feeds.url} = ${url}
			RETURNING ${feedFollows.id}
		`)
		if (r.length != 1)
			throw Error('no match for url')
	},
	deleteFeedFollow: async (userId: string, url: string) => {
		await db_[0].execute(sql`
  			DELETE FROM ${feedFollows}
			USING ${feeds}
			WHERE ${feedFollows.feedId} = ${feeds.id}
			AND ${feedFollows.userId} = ${userId}
			AND ${feeds.url} = ${url}
		`)
	},
	listFollowsForUser: async (userId: string) =>
		(await db_[0].select({name: feeds.name})
			.from(feedFollows)
			.innerJoin(feeds,
				and(eq(feeds.id, feedFollows.feedId),
				    eq(feedFollows.userId, userId)
				)
			)
		).map(e => e.name)
})

export type PostQueries = {
	createPost: (post: Item, feedId: string) => Promise<void>
	getPostsForUser: (userId: string, limit: number) => Promise<Item[]>
}

export const postQueriesWithDb = (db_: ReturnType<typeof db>): PostQueries => ({
	createPost: async (post: Item, feedId: string) => {
		const pubDate = new Date(post.pubDate)
		await db_[0].insert(posts)
			.values({title: post.title,
				url: post.link,
				description: post.description,
				publishedAt: pubDate,
				feedId: feedId})
			.onConflictDoNothing()
	},
	getPostsForUser: async (userId: string, limit: number) =>
		(await db_[0].select({	title: posts.title,
					url: posts.url,
					description: posts.description,
					publishedAt: posts.publishedAt,
				   })
			.from(posts)
			.innerJoin(feedFollows,
				and(eq(posts.feedId, feedFollows.feedId),
				    eq(feedFollows.userId, userId)
				)
			)
			.orderBy(desc(posts.publishedAt))
			.limit(limit)
		)
			.map(e => ({
					title: e.title,
					link: e.url,
					description: e.description,
					pubDate: `${e.publishedAt}`
				} as Item))
})

