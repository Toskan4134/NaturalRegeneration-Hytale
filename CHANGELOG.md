# Changelog

All notable changes to this project will be documented in this file.

## [1.2.1] - 2026-12-07

### Changed
- `HealthCap` in the config is now an object with `Min` and `Max`, matching `/nr healthcap --min --max` and the menu. Older configs are migrated automatically: `HealthCap` as text becomes `HealthCap.Max` and `MinHealth` becomes `HealthCap.Min`
- `/nr status` shows the health cap as `min ..., max ...`
- `Hytale:Beds` is now an optional dependency: without it the mod still loads and only the sleep options do nothing
- README rewritten for the 1.2 features

### Fixed
- The update notice for operators kept the result of the first check, so a version released while the server was running was never announced
- A failed update check no longer stops all later checks

---

## [1.2.0] - 2026-12-07

### Changed
- Updated to Hytale 0.7.7
- Now depends on the built-in `Hytale:Beds` plugin

### Added
- **Settings Menu**: `/nr menu` opens an in-game menu to change every option, with tooltips, HP/% selectors, validation, and "Restore defaults" and "Cancel" buttons
- **Minimum Health**: regeneration only happens above a configurable health (`MinHealth`), absolute or percentage
- **Percentage Amount**: regeneration amount accepts HP (`2`) or a percentage of max health (`2%`), via `/nr amount <value>`
- **Sleep Boost**: regeneration is multiplied while sleeping in a bed (`SleepMultiplier`, default `2.0`, `/nr sleepmultiplier <x>`)
- **Sleep Skips Delay**: in bed, regeneration starts right away without waiting for `DelaySeconds` (`SleepSkipsDelay`, default `true`, `/nr sleepskipdelay <true/false>`)
- `/nr status` shows the mod version and the new options

### Breaking
- `/nr healthcap <value>` is now `/nr healthcap --min=<value> --max=<value>` (both optional) and sets both health limits
- Config key `AmountHP` (number) is replaced by `Amount` (text). Old configs are migrated automatically on load

### Fixed
- Damage to one entity could reset or block another player's regeneration (tracking now uses the player's UUID)
- Only player damage is tracked now
- Damage that another system cancels (invulnerability, friendly fire) no longer resets the regeneration delay
- Changing worlds no longer resets the damage delay
- Invalid values in the config file are logged and replaced by their default instead of being silently ignored
- `0%` and `0.0` disable a health limit like `0` does; values such as `NaN` or `Infinity` are rejected
- `/nr healthcap` refuses a minimum above the maximum when both use the same unit
- Possible crash in the join notice and in the regeneration tick when data is not ready yet

### New Configuration Options

| Option | Default | Description |
|--------|---------|-------------|
| `Amount` | `"1"` | Health restored per tick (`"2"` for HP, `"2%"` for percentage of max health), replaces `AmountHP` |
| `MinHealth` | `""` | Health required to regenerate (absolute or percentage) |
| `SleepMultiplier` | `2.0` | Regeneration multiplier while sleeping |
| `SleepSkipsDelay` | `true` | Regenerate in bed without waiting for the damage delay |

---

## [1.1.0] - 2025-01-18

### Added

#### Health Cap
- Added configurable health cap to limit regeneration
- Supports absolute values (`80` = won't heal above 80 HP)
- Supports percentage values (`80%` = won't heal above 80% of max HP)
- New command: `/nr healthcap <value>` to configure in-game
- Set to `none` or empty to disable (default behavior)

#### Update Checker
- Automatically checks for new versions from GitHub and CurseForge
- Runs on server startup and every 12 hours while running
- Logs update notifications to console when new version is available
- Notifies operators (players with `*` permission) when they join
- Can be disabled via `CheckForUpdates` config option

### New Configuration Options

| Option | Default | Description |
|--------|---------|-------------|
| `HealthCap` | `""` | Max HP to regenerate to (absolute or percentage) |
| `CheckForUpdates` | `true` | Enable/disable update checking |

### New Commands

| Command | Description |
|---------|-------------|
| `/nr healthcap <value>` | Set health cap (`80`, `80%`, or `none`) |

---

## [1.0.0] - 2025-01-17

### Added
- Initial release
- Automatic health regeneration after configurable delay
- Configurable regeneration amount and interval
- In-game commands for configuration (`/nr`)
- Persistent JSON configuration
- Optimized for server performance
