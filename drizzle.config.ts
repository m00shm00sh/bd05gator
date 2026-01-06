import { defineConfig } from "drizzle-kit"
import { spawnSync } from 'node:child_process'

const dbUrl = spawnSync('tsx', ['dumpDbUrl.ts'], {encoding: 'utf8'}).stdout

export default {
	schema: "src/schema",
	out: "src/_gen/sql",
	dialect: "postgresql",
	dbCredentials: {
		url: dbUrl,
	},
}
