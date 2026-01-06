import { XMLParser } from 'fast-xml-parser'

export type Item = {
	title: string
	link: string
	description: string
	pubDate: string
}

export type Channel = {
	title: string
	link: string
	description: string
	item: Item[]
}

const vOrUndef = <V>(o: object, k: string, exp: boolean = false): V | undefined => {
	if (o === undefined) {
		if (exp)
			throw Error(`expected object`)
		return undefined
	}
	if (k in o)
		return (o as Record<string, V>)[k]
	if (exp)
		throw Error(`expected ${k}`)
	return undefined
}
const toArray = (o: object): object[] => Array.isArray(o) ? o : [o]

export const fetchRss = async (url: string): Promise<Channel> => {
	const res = await fetch(url, { headers: { 'User-agent': 'gator' }})
	const root = new XMLParser().parse(await res.text())
	const rss = vOrUndef<object>(root, 'rss', true)!
	const channel = vOrUndef<object>(rss, 'channel', true)!
	const cTitle = vOrUndef<string>(channel, 'title', true)!
	const cLink = vOrUndef<string>(channel, 'link', true)!
	const cDesc = vOrUndef<string>(channel, 'description', true)!
	const cItems = vOrUndef<object>(channel, 'item', true)!
	const items = toArray(cItems)
		.map(e => {
			const title = vOrUndef<string>(e, 'title')
			const link = vOrUndef<string>(e, 'link')
			const description = vOrUndef<string>(e, 'description')
			const pubDate = vOrUndef<string>(e, 'pubDate')
			if (!title || !link || !description || !pubDate)
				return undefined
			return { title, link, description, pubDate  } as Item
		}).filter(e => !!e)
	return {
		title: cTitle,
		link: cLink,
		description: cDesc,
		item: items
	}
}
	

