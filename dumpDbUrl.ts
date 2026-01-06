import { loadConfig } from './src/config'

const c = await loadConfig()

console.log(c.dbUrl)
