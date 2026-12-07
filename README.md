# Natural Regeneration

A Hytale server plugin that passively regenerates player health after not taking damage for a configurable period of time.

## Features

- Automatic health regeneration after a delay period
- Fully configurable via an in-game menu (`/nr menu`) or commands
- Persistent configuration saved to JSON
- Optimized for server performance
- **Health Cap** - Limit regeneration to a maximum HP value (absolute or percentage)
- **Minimum Health** - Only regenerate while above a given HP value (absolute or percentage), so low health still forces you to eat
- **Sleep Boost** - Regenerate faster while sleeping in a bed
- **Permissions** - `/nr` requires the `naturalregeneration` permission
- **Update Checker** - Automatically checks GitHub and CurseForge for new versions on startup and every 12 hours, notifies operators when they join

## How It Works

1. When a player takes damage, their regeneration timer resets
2. After the configured delay (default: 10 seconds), health regeneration begins
3. Health regenerates at the configured rate until the player reaches max health or takes damage again

## Commands

| Command | Description |
|---------|-------------|
| `/nr` | Shows help and available subcommands |
| `/nr menu` | Open the settings menu |
| `/nr status` | Display the mod version and current configuration |
| `/nr toggle` | Enable or disable regeneration |
| `/nr delay <seconds>` | Set delay before regeneration starts |
| `/nr amount <value>` | Set health regenerated per tick (`2` for HP, `2%` for percentage of max health) |
| `/nr interval <seconds>` | Set time between regeneration ticks |
| `/nr healthcap --min=<value> --max=<value>` | Set the health limits for regeneration (`80`, `80%` or `none`). Both are optional |
| `/nr sleepmultiplier <x>` | Regeneration multiplier while sleeping (`1` disables the boost) |
| `/nr sleepskipdelay <true/false>` | Regenerate in bed without waiting for the damage delay |

**Aliases:** `/naturalregeneration`, `/naturalregen`, `/nr`

**Permission:** `naturalregeneration` (operators have it by default). Grant it to other groups with your permissions setup to let them configure the mod.

## Configuration

Configuration is automatically saved to `Server/mods/Toskan4134_NaturalRegeneration/NaturalRegeneration.json`

| Option | Default | Description |
|--------|---------|-------------|
| `Enabled` | `true` | Whether regeneration is active |
| `DelaySeconds` | `10.0` | Seconds after damage before regen starts |
| `Amount` | `"1"` | Health restored per regeneration tick (`"2"` for HP, `"2%"` for percentage of max health) |
| `IntervalSeconds` | `1.0` | Seconds between regeneration ticks |
| `HealthCap` | `""` | Max HP to regenerate to (`"80"` for absolute, `"80%"` for percentage, `""` for no cap) |
| `MinHealth` | `""` | Health required to regenerate (`"30"` for absolute, `"30%"` for percentage, `""` always regenerates) |
| `SleepMultiplier` | `2.0` | Regeneration multiplier while sleeping (`1.0` disables the boost) |
| `SleepSkipsDelay` | `true` | Regenerate in bed right away, ignoring `DelaySeconds` |
| `CheckForUpdates` | `true` | Whether to check for plugin updates |

### Example Configuration

```json
{
    "Enabled": true,
    "DelaySeconds": 10.0,
    "Amount": "1",
    "IntervalSeconds": 1.0,
    "HealthCap": "80%",
    "MinHealth": "30%",
    "SleepMultiplier": 2.0,
    "SleepSkipsDelay": true,
    "CheckForUpdates": true
}
```

### Health Cap Examples

- `"80"` - Won't heal above 80 HP (absolute value)
- `"80%"` - Won't heal above 80% of max HP (percentage)
- `""` - No cap, heal to full health (default)

Percentages (in `Amount`, `HealthCap` and `MinHealth`) are relative to the player's current max health, so they scale with armor bonuses.

### Health Range Command Examples

- `/nr healthcap --max=80%` - Change only the cap
- `/nr healthcap --min=30%` - Change only the minimum
- `/nr healthcap --min=30% --max=80%` - Change both at once
- `/nr healthcap --min=none --max=none` - Disable both

### Minimum Health Examples

- `"30%"` - Below 30% of max HP you won't regenerate, you have to eat
- `"20"` - Below 20 HP you won't regenerate
- `""` - Always regenerate (default)

### Update Checker

The plugin automatically checks for updates from GitHub and CurseForge:
- Checks on server startup
- Checks every 12 hours while the server is running
- Logs to console when a new version is available
- Notifies operators (players with `*` permission) when they join

## Installation

1. Build the plugin JAR file
2. Place the JAR in your server's `mods` folder
3. Start/restart the server
4. Configure using in-game commands or edit the config file

## Building

```bash
./gradlew build
```

The compiled JAR will be located in `build/libs/`

## License

MIT License

## Author

Toskan4134
