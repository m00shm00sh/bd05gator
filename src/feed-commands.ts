import process from 'node:process'
import type { Context, Handler, LoggedInHandler } from './context'
import { requireLogin } from './context'
import { fetchRss } from './rss'

const doAgg = async (c: Context, args: string[]) => {
	if (args.length != 1)
		throw Error('expected 1 arg')
	const dur = durationToMsec(args[0])

	const scrapeNext = async () => {
		const {url, id} = await c.feedQueries.getNextFeedToFetch()
		await c.feedQueries.markFeedFetched(url)
		try {
			const rss = await fetchRss(url)
			for (const i of rss.item) {
				await c.postQueries.createPost(i, id)
			}
		} catch (e) {
			console.log(`${url}: ${e}`)
		}
        }

	let cancelFlag = false
	console.log(`collecting every ${args[0]}`)
	;(function doLoop() {
		setTimeout(async () => {
			await scrapeNext()
			if (!cancelFlag)
				doLoop()
		}, dur)
	})()

	await new Promise<void>((res) => {
		process.on("SIGINT", () => {
			console.log("Shutting down feed aggregator...")
			cancelFlag = true
			res()
		})
	})
}

const doAddFeed: LoggedInHandler = async (c: Context, args: string[]) => {
	const userId = c.userId!
	if (args.length != 2)
		throw Error('expected 2 args')
	await c.feedQueries.addFeed({name: args[0], url: args[1], userId})
	await c.feedFollowQueries.addFeedFollow(userId, args[1])
	console.log(`${c.config.currentUserName}: added "${args[0]}" "${args[1]}`)
}

const doListFeeds = async (c: Context, _1: string[]) => {
	const feeds = await c.feedQueries.listFeeds()
	console.log(feeds)
}

const doBrowse: LoggedInHandler = async (c: Context, args: string[]) => {
	const userId = c.userId!
	const lim = args.length == 1 ? Number.parseInt(args[0]) : 2
	const entries = await c.postQueries.getPostsForUser(userId, lim)
	console.log(entries)
}

export const feedCommands: Record<string, Handler> = {
	'agg': doAgg,
	'addfeed': requireLogin(doAddFeed),
	'feeds': doListFeeds,
	'browse': requireLogin(doBrowse),
}

// hrs=[3] mins=[4] secs=[5] msecs=[6]
const DURATION_RX = RegExp(
    '^(' +
        '(?!$)' +
        '((?=\\d)' +
            '(\\d+h)?' +
            '(\\d+m)?' +
            '(\\d+s)?' +
	    '(\\d+ms)?' +
        ')??' +
    ')+$',
)

const parseDuration = (t: string): [string, string, string, string] => {
    const m = t.match(DURATION_RX)
    if (!m) throw Error('bad format')
    const h_ = (m[3] ?? '0').replace('h', '')
    const m_ = (m[4] ?? '0').replace('m', '')
    const s_ = (m[5] ?? '0').replace('s', '')
    const ms_ = (m[6] ?? '0').replace('ms', '')
    return [h_, m_, s_, ms_]
}

export const durationToMsec = (t: string): number => {
    const [h_, m_, s_, ms_] = parseDuration(t).map((e) => Number(e))
    return Math.round((h_ * 3600 + m_ * 60 + s_) * 1000 + ms_)
}

