<img src="assets/icon.png" alt="UniversalAdmin Placeholders" width="96" align="right">

# UniversalAdmin Placeholders

[![Build](https://github.com/universaladmin-mc/universaladmin-placeholders/actions/workflows/build.yml/badge.svg)](https://github.com/universaladmin-mc/universaladmin-placeholders/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)
[![Release](https://img.shields.io/github/v/release/universaladmin-mc/universaladmin-placeholders?label=release)](https://github.com/universaladmin-mc/universaladmin-placeholders/releases/latest)

[PlaceholderAPI](https://modrinth.com/plugin/placeholderapi) placeholders with
what UniversalAdmin knows: the online count without vanished players, mutes,
warnings, nicks, staff ranks, open reports and network counts, for scoreboards,
tab lists, chat formats and holograms.

An official extension for
[UniversalAdmin](https://github.com/universaladmin-mc/UniversalAdmin), the free
all-in-one admin plugin for Paper.

## What it does

- **An online count that keeps the secret:** `%universaladmin_online%` leaves
  out vanished players.
- **About the player:** muted and for how long, warnings, nick, staff rank,
  vanished, frozen.
- **About the server:** staff online, open reports, maintenance, and the players
  of a whole network.
- **Quick enough for every tick:** all values come from memory.

## Requirements

| | Supported versions |
|---|---|
| Paper | 1.21.7 - 1.21.11, 26.1.1 - 26.4.1 |
| Java | the one your Paper version needs (21 or newer) |
| UniversalAdmin | 1.3 or newer; some placeholders need more, see below |
| PlaceholderAPI | 2.11.6 or newer |

Tried on Paper 1.21.11 with PlaceholderAPI 2.12.3. Purpur is built on Paper and
can run it, too, but is not tested. Spigot, CraftBukkit and Folia are not
supported.

## Installation

1. Put `universaladmin-placeholderapi-<version>.jar` from the
   [releases](https://github.com/universaladmin-mc/universaladmin-placeholders/releases)
   next to UniversalAdmin and PlaceholderAPI into `plugins/`.
2. Restart the server. `/admin modules` lists the extension.

`/papi parse me %universaladmin_online%` shows whether it works. You do not need
`/papi ecloud download`.

UniversalAdmin 1.6 or newer looks for new versions of the extension along with
its own.

## Placeholders

Each one is written `%universaladmin_<name>%`. `/papi info universaladmin` lists
them in the game.

| Name | Value |
|---|---|
| `vanished`, `staffmode`, `frozen`, `godmode` | yes or no |
| `muted` | yes or no, for any kind of mute |
| `chat_muted`, `voice_muted` | yes or no, for each kind (UniversalAdmin 1.5 or newer) |
| `mute_reason`, `mute_remaining` | The reason, and how long it still lasts; empty if not muted |
| `warnings`, `punishments` | Warnings in force; every punishment there ever was |
| `nicked`, `nick` | yes or no; the nick, empty without one (UniversalAdmin 1.7 or newer) |
| `rank`, `rank_id` | The [staff rank](https://universaladmin-mc.github.io/UniversalAdmin/user/team/), e.g. `Moderator` and `moderator`; empty without one and for staff under a nick (UniversalAdmin 2.4 or newer) |
| `online`, `staff_online` | Players and staff online, without vanished ones |
| `vanished_count` | Vanished players online |
| `open_reports` | Open reports |
| `maintenance` | yes or no |
| `server` | The name of this server in the network |
| `network_online`, `network_servers` | Players without vanished ones, and servers, in the whole network |
| `network_online_<server>` | Players on that server, without vanished ones |

## Good to know

- Mutes, warnings and punishments are empty for players who are offline: they
  are loaded when a player joins.
- `vanished_count` says that somebody is there. Show it only to your staff.
- A placeholder is empty while its module is switched off in UniversalAdmin.

## Support

- Documentation:
  [UniversalAdmin Placeholders](https://universaladmin-mc.github.io/UniversalAdmin/extensions/placeholderapi/)
- Bugs and ideas:
  [issues of UniversalAdmin](https://github.com/universaladmin-mc/UniversalAdmin/issues),
  the one place for all extensions

## Building

```bash
./gradlew build   # build/libs/universaladmin-placeholderapi-<version>.jar
```

It compiles against the UniversalAdmin release named in `gradle.properties`
(from Modrinth's Maven repository); `-PuniversaladminJar=<path>` takes a jar you
built yourself instead. The build also checks the result against the oldest and
the newest supported version of Paper, UniversalAdmin and PlaceholderAPI.

For a release: raise `version` in `build.gradle.kts`, add a section to the
[changelog](CHANGELOG.md) and push the tag `v<version>`. The release workflow
publishes it.

## License

[GNU GPL v3.0 or later](LICENSE).
