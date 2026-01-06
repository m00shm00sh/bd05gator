import type { Config } from './config'

import type { UserQueries, FeedQueries, FeedFollowQueries, PostQueries } from './queries'
import { db, userQueriesWithDb, feedQueriesWithDb, feedFollowQueriesWithDb, postQueriesWithDb } from './queries'

export type Context = {
	config: Config
	shutdownDb: () => Promise<void>
	userId?: string|undefined
	userQueries: UserQueries
	feedQueries: FeedQueries
	feedFollowQueries: FeedFollowQueries
	postQueries: PostQueries
}

export const fromConfig = async (c: Config): Promise<Context> => {
	const dbInst = db(c)
	const uName = c.currentUserName
	const userQueries = userQueriesWithDb(dbInst)
	const userId = uName ? await userQueries.findUserByName(uName) : undefined
	return {
		config: c,
		userId,
		shutdownDb: dbInst[1],
		userQueries,
		feedQueries: feedQueriesWithDb(dbInst),
		feedFollowQueries: feedFollowQueriesWithDb(dbInst),
		postQueries: postQueriesWithDb(dbInst),
	}
}

export type Handler = (c: Context, args: string[]) => Promise<void>
export type LoggedInHandler = (c: Context, args: string[]) => Promise<void>

export const requireLogin = (l: LoggedInHandler): Handler =>
	async (c: Context, args: string[]) => {
		const uid: string|undefined = c.userId
		if (!uid)
			throw Error('no active user')
		await l(c, args)
	}

	
