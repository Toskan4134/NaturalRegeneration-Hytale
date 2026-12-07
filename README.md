# Natural Regeneration

A Hytale server plugin that passively regenerates player health after not taking damage for a configurable period of time.

**Requires Hytale 0.7.7 or newer.**

## Features

- **Natural regeneration** - Health comes back over time after a few seconds without taking damage
- **Settings menu** - Change everything in-game with `/nr menu`, no file editing needed
- **Fixed or percentage healing** - Heal a fixed amount of HP or a percentage of max health
- **Health cap** - Only regenerate between a minimum and a maximum health, in HP or percentage
- **Sleep boost** - Heal faster in a bed, and optionally start right away without waiting for the damage delay
- **Permissions** - `/nr` requires the `naturalregeneration` permission
- **Update checker** - Checks GitHub and CurseForge on startup and every 12 hours, and tells operators when they join

## How It Works

1. When a player takes damage, their regeneration timer resets
2. After the delay (default: 10 seconds), health starts coming back at the configured amount and interval
3. Regeneration stops at the maximum health cap (or full health) and starts again after the next hit
4. Below the minimum health cap, players do not regenerate and have to eat or use potions
5. In a bed, the heal amount is multiplied and, if enabled, healing starts right away

Only players regenerate, and only real damage resets the timer: hits that are cancelled (for example by invulnerability) do not count.

## Settings Menu

Open it with `/nr menu`. Every option has a tooltip explaining what it does.

- **Regeneration on** - Master switch. When it is off, the rest of the menu is dimmed but can still be edited
- **Regeneration** - Delay after damage, heal interval and heal amount (HP or % of max health)
- **Health cap** - Tick *Minimum* or *Maximum* to turn each limit on, then pick the value and the unit
- **Sleep** - Heal multiplier in bed and whether to heal right away in bed
- **General** - Update checker

Press **Save** to apply. Invalid values (a heal amount of 0, negative numbers, a minimum above the maximum) are shown in red and nothing is changed. **Restore defaults** fills the form with the default values without saving, and **Cancel** closes the menu without saving.

## Commands

| Command | Description |
|---------|-------------|
| `/nr` | Shows help and available subcommands |
| `/nr menu` | Open the settings menu |
| `/nr status` | Show the mod version and current configuration |
| `/nr toggle` | Enable or disable regeneration |
| `/nr delay <seconds>` | Seconds without damage before regeneration starts |
| `/nr interval <seconds>` | Seconds between heals |
| `/nr amount <value>` | Health restored per heal (`2` for HP, `2%` for percentage of max health) |
| `/nr healthcap --min=<value> --max=<value>` | Health limits for regeneration (`80`, `80%` or `none`). Both are optional |
| `/nr sleepmultiplier <x>` | Heal multiplier while in a bed (`1` disables the boost) |
| `/nr sleepskipdelay <true/false>` | Heal right away in a bed, ignoring the damage delay |

**Aliases:** `/naturalregeneration`, `/naturalregen`, `/nr`

**Permission:** `naturalregeneration` (operators have it by default). Grant it to other groups with your permissions setup to let them configure the mod.

### Health Cap Examples

- `/nr healthcap --max=80%` - Stop regenerating at 80% of max health
- `/nr healthcap --min=30%` - Do not regenerate below 30%, players have to eat
- `/nr healthcap --min=20 --max=90%` - Units can be mixed
- `/nr healthcap --min=none --max=none` - Turn both limits off

An argument that is left out keeps its current value. A minimum above the maximum is refused when both use the same unit.

## Configuration

Configuration is saved to `Server/mods/Toskan4134_NaturalRegeneration/NaturalRegeneration.json`. The menu and the commands save it right away. If you edit the file by hand, do it while the server is stopped.

| Option | Default | Description |
|--------|---------|-------------|
| `Enabled` | `true` | Whether regeneration is active |
| `DelaySeconds` | `10.0` | Seconds after damage before regeneration starts |
| `IntervalSeconds` | `1.0` | Seconds between heals |
| `Amount` | `"1"` | Health restored per heal (`"2"` for HP, `"2%"` for percentage of max health) |
| `HealthCap.Min` | `""` | Only regenerate above this health (`"30"`, `"30%"`, or `""` to always regenerate) |
| `HealthCap.Max` | `""` | Stop regenerating at this health (`"80"`, `"80%"`, or `""` for full health) |
| `SleepMultiplier` | `2.0` | Heal multiplier while in a bed (`1.0` disables the boost) |
| `SleepSkipsDelay` | `true` | Heal right away in a bed, ignoring `DelaySeconds` |
| `CheckForUpdates` | `true` | Whether to check for plugin updates |

Percentages are relative to the player's current max health, so they scale with armor bonuses. `0`, `none` and `off` turn a health limit off. An invalid value in the file is logged as a warning and replaced by its default, so the plugin still loads.

### Example Configuration

```json
{
    "Enabled": true,
    "DelaySeconds": 10.0,
    "IntervalSeconds": 1.0,
    "Amount": "1",
    "HealthCap": {
        "Min": "30%",
        "Max": "80%"
    },
    "SleepMultiplier": 2.0,
    "SleepSkipsDelay": true,
    "CheckForUpdates": true
}
```

### Update Checker

The plugin checks GitHub and CurseForge for new versions:
- On server startup and every 12 hours while the server is running
- Logs to the console when a new version is available
- Notifies operators (players with the `*` permission) when they join

## Installation

1. Download the latest `NaturalRegeneration-x.y.z.jar` from [CurseForge](https://www.curseforge.com/hytale/mods/naturalregeneration) or [GitHub Releases](https://github.com/Toskan4134/NaturalRegeneration-Hytale/releases)
2. Place the JAR in your server's `mods` folder (for single player: `%APPDATA%\Hytale\UserData\Mods` and enable it in the world settings)
3. Start or restart the server
4. Configure it with `/nr menu`

### Updating from older versions

Your configuration is migrated automatically the first time the server starts:
- `AmountHP` (1.1.x) becomes `Amount`
- `HealthCap` as plain text (1.1.x and 1.2.0) becomes `HealthCap.Max`
- `MinHealth` (1.2.0) becomes `HealthCap.Min`

The command `/nr healthcap <value>` is now `/nr healthcap --max=<value>`.

## Building

Requires Java 25 and Hytale installed with the official launcher (the build compiles against its server).

```bash
./gradlew build
```

The compiled JAR will be located in `build/libs/`. Tests run as part of the build.

## License

MIT License

## Author

Toskan4134

## Social Networks
[Discord](https://discord.toskan.es) - [X / Twitter](https://x.com/toskan4134)
