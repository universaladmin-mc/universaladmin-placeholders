<img src="assets/icon.png" alt="UniversalAdmin Placeholders" width="96" align="right">

# UniversalAdmin Placeholders

[![Build](https://github.com/universaladmin-mc/universaladmin-placeholders/actions/workflows/build.yml/badge.svg)](https://github.com/universaladmin-mc/universaladmin-placeholders/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)
[![Modrinth](https://img.shields.io/badge/Modrinth-universaladmin--placeholders-00AF5C)](https://modrinth.com/plugin/universaladmin-placeholders)

[PlaceholderAPI](https://modrinth.com/plugin/placeholderapi) placeholders for
UniversalAdmin: the online count without vanished players, mutes, warnings,
nicks, open reports, maintenance and network counts.

An official extension for [UniversalAdmin](https://github.com/universaladmin-mc/UniversalAdmin),
the free all-in-one admin plugin for Paper. Needs Paper 1.21.7 and
UniversalAdmin 1.3 or newer, and PlaceholderAPI.

| `%universaladmin_...%` | |
|---|---|
| `vanished`, `staffmode`, `frozen`, `godmode` | yes/no, about the player |
| `muted`, `chat_muted`, `voice_muted` | yes/no; the last two tell chat and voice mutes apart (UniversalAdmin 1.5 or newer) |
| `mute_reason`, `mute_remaining` | empty if not muted |
| `warnings`, `punishments` | warnings in force; every punishment ever |
| `nicked`, `nick` | yes/no; the nick, empty without one (UniversalAdmin 1.7 or newer) |
| `rank`, `rank_id` | the [staff rank](https://universaladmin-mc.github.io/UniversalAdmin/user/team/), e.g. `Moderator` and `moderator`; empty without one and for staff under a nick (UniversalAdmin 2.4 or newer) |
| `online`, `staff_online` | without vanished players |
| `vanished_count`, `open_reports`, `maintenance` | |
| `server`, `network_online`, `network_servers`, `network_online_<server>` | network mode |

Mutes, warnings and punishments are empty for players who are offline: they
are loaded when a player joins.

- **Documentation:** [https://universaladmin-mc.github.io/UniversalAdmin/extensions/placeholderapi/](https://universaladmin-mc.github.io/UniversalAdmin/extensions/placeholderapi/)
- **Download:** [Modrinth](https://modrinth.com/plugin/universaladmin-placeholders) or the
  [releases](https://github.com/universaladmin-mc/universaladmin-placeholders/releases) - put the
  jar next to UniversalAdmin and PlaceholderAPI in `plugins/`. The update
  check of UniversalAdmin 1.6 and newer covers this extension too.
- **Bugs and ideas:** [UniversalAdmin's issues](https://github.com/universaladmin-mc/UniversalAdmin/issues)

## Building

```bash
./gradlew build   # build/libs/universaladmin-placeholderapi-<version>.jar
```

It compiles against the UniversalAdmin release named in `gradle.properties`
(from Modrinth's Maven repository); `-PuniversaladminJar=<path>` builds
against a local UniversalAdmin build instead. The build also checks the jar
against the oldest and newest supported Paper, UniversalAdmin and
PlaceholderAPI (`binaryCompatibility`). Releases: bump `version` in
`build.gradle.kts`, add a `CHANGELOG.md` section, tag `v<version>` - the
release workflow publishes to GitHub and Modrinth.

## License

[GNU GPL v3.0 or later](LICENSE).
