import type { Context, Handler, LoggedInHandler } from './context'
import { requireLogin } from './context'

const doFollow: LoggedInHandler = async (c: Context, args: string[]) => {
	const userId = c.userId!
	if (args.length != 1)
		throw Error('expected 1 arg')
	await c.feedFollowQueries.addFeedFollow(userId, args[0])
	console.log(`${c.config.currentUserName}: followed ${args[0]}`)
}

const doListFollowing: LoggedInHandler = async (c: Context, _1: string[]) => {
	const userId = c.userId!
	const l = await c.feedFollowQueries.listFollowsForUser(userId)
	console.log(`${c.config.currentUserName}: following ${l.join(", ")}`)
}

const doUnfollow: LoggedInHandler = async (c: Context, args: string[]) => {
	const userId = c.userId!
	if (args.length != 1)
		throw Error('expected 1 arg')
	await c.feedFollowQueries.deleteFeedFollow(userId, args[0])
	console.log(`${c.config.currentUserName}: unfollowed ${args[0]}`)
}

export const feedFollowCommands: Record<string, Handler> = {
	'follow': requireLogin(doFollow),
	'following': requireLogin(doListFollowing),
	'unfollow': requireLogin(doUnfollow)
}
