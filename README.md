BootDev Gator, with JS, as per instructions, more or less.

# Usage
# npm run start ...

# Config file
A `gator.json` is expected in `~/.config/bootdev` with contents:
```
{
    db_url: [drizzle url],
    current_user_name: [string]
}

```

Commands:
- `reset` - clears DB
- `register $1` - registers new user in first arg
- `login $1` - logs in user in first arg
- `users` - lists all registered users
- `follow $1` - have logged-in user follow URL in first arg
- `unfollow $1` - have logged-in user unfollow URL in first arg
- `following` - list all feeds that logged-in user follows
- `addfeed $1 $2` - add feed with name in first arg and url in second arg to DB and have logged-in user follow it
- `feeds` - list all feeds
- `agg $1` - aggregate all feeds at interval specified in first arg
- `browse [$1]` - show latest posts from feeds logged-in user follows with optional limit in first arg

