import { pgTable, unique, timestamp, uuid, text } from "drizzle-orm/pg-core";

const _idAudit = {
	id: uuid("id").primaryKey().defaultRandom().notNull(),
	createdAt: timestamp("created_at").notNull().defaultNow(),
	updatedAt: timestamp("updated_at")
		.notNull()
		.defaultNow(),
}

export const users = pgTable("users", {
	..._idAudit,
	name: text("name").notNull().unique(),
})

export const feeds = pgTable("feeds", {
	..._idAudit,
	name: text("name").notNull(),
	url: text("url").notNull().unique(),
	userId: uuid("user_id").notNull().references(() => users.id, {onDelete: 'cascade'}),
	lastFetchedAt: timestamp("last_fetched_at"),
})

export const feedFollows = pgTable("feed_folows", {
	..._idAudit,
	userId: uuid("user_id").notNull().references(() => users.id, {onDelete: 'cascade'}),
	feedId: uuid("feed_id").notNull().references(() => feeds.id, {onDelete: 'cascade'}),
}, (t) => [
	unique().on(t.userId, t.feedId)
])

export const posts = pgTable("posts", {
	..._idAudit,
	title: text("title").notNull(),
	url: text("url").notNull().unique(),
	description: text("description").notNull(),
	publishedAt: timestamp("published_at").notNull(),
	feedId: uuid("feed_id").notNull().references(() => feeds.id, {onDelete: 'cascade'}),
})

