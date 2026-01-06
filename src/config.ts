import { readFile, writeFile } from 'node:fs/promises'
import { homedir } from 'node:os'

export type Config = {
	currentUserName: string
	dbUrl: string
}

const fetchConfigItem = <V>(o: object, k: string): V|undefined =>
	k in o ? (o as Record<string, V>)[k] : undefined

const fetchConfigItemOrThrow = <V>(o: object, k: string): V => {
	const v = fetchConfigItem<V>(o, k)
	if (v !== undefined)
		return v
	throw Error(`missing ${k}`)
}

export const loadConfig = async (): Promise<Config> => {
	const data = await readFile(`${homedir()}/.config/bootdev/gator.json`, { encoding: 'utf8' })
	const json = JSON.parse(data)
	const c: Partial<Config> = {}
	c.currentUserName = fetchConfigItemOrThrow(json, 'current_user_name')
	c.dbUrl = fetchConfigItemOrThrow(json, 'db_url')
	return c as Config
}

export const saveConfig = async (c: Config): Promise<void> => {
	const json = {
		'current_user_name': c.currentUserName,
		'db_url': c.dbUrl,
	}
	await writeFile(`${homedir()}/.config/bootdev/gator.json`, JSON.stringify(json))
}
