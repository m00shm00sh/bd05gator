import type { Context, Handler } from './context'

const doLogin = async (c: Context, args: string[]) => {
	if (args.length != 1)
		throw Error('expected 1 arg')
	const uid = await c.userQueries.findUserByName(args[0])
	if (uid === undefined)
		throw Error('no match for name')
	c.userId = uid
	c.config.currentUserName = args[0]
}

const doRegister = async (c: Context, args: string[]) => {
	if (args.length != 1)
		throw Error('expected 1 arg')
	c.userId = await c.userQueries.createUser(args[0])
	c.config.currentUserName = args[0]
}

const doReset = async (c: Context, args: string[]) => {
	if (args.length != 0)
		throw Error('expected 0 args')
	await c.userQueries.deleteUsers()
}

const doList = async (c: Context, args: string[]) => {
	const uName = c.config.currentUserName
	const users = (await c.userQueries.getAllUsers())
		.map(e => `${e}${e === uName ? ' (current)' : ''}`)
	console.log(users.join('\n'))
}
	
export const userCommands: Record<string, Handler> = {
	'login': doLogin,
	'register': doRegister,
	'reset': doReset,
	'users': doList,
}
