import process from 'node:process'
import { loadConfig, saveConfig } from './config'
import { fromConfig } from './context'
import type { Handler } from './context'

import { feedCommands } from './feed-commands'
import { feedFollowCommands } from './feed-follow-commands'
import { userCommands } from './user-commands'

const commands: Record<string, Handler> = {
	...userCommands,
	...feedCommands,
	...feedFollowCommands,
}

const main = async (args: string[]) => {
	let onShutdown: (() => void)|undefined
	try {
		const c = await fromConfig(await loadConfig())
		if (args.length < 1)
			throw Error('expected command')
		const [,, cmdName, ...cargs] = args
		const cmd = commands[cmdName]
		if (cmd === undefined)
			throw Error('unrecognized command')
		onShutdown = () => c.shutdownDb()
		await cmd(c, cargs)
		onShutdown()
		await saveConfig(c.config)
	} catch (e) {
		if (onShutdown !== undefined)
			onShutdown()
		console.log(e)
		process.exitCode = 1
	}
}

await main(process.argv)
