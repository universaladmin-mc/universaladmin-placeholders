# Changelog

Format follows [Keep a Changelog](https://keepachangelog.com/). Versions up
to 1.5.0 were released together with UniversalAdmin from its repository -
see [its changelog](https://github.com/universaladmin-mc/UniversalAdmin/blob/main/CHANGELOG.md).

## [2.1.0] - 2026-12-29

### Added

- `%universaladmin_rank%` and `%universaladmin_rank_id%`: the staff rank of a
  player, e.g. `Moderator` and `moderator`, for tab lists, name tags and chat
  formats. Empty without a rank, and for staff who play under a nick
  (UniversalAdmin 2.4 or newer).

## [2.0.0] - 2026-12-29

### Added

- `%universaladmin_nicked%` and `%universaladmin_nick%` (UniversalAdmin 1.7 or
  newer).
- `%universaladmin_chat_muted%` and `%universaladmin_voice_muted%`, for the
  separate chat and voice mutes of UniversalAdmin 1.5 and newer.
- `/papi info universaladmin` lists every placeholder.
- `permanent` in `%universaladmin_mute_remaining%` is in the language of the
  player's game (UniversalAdmin 1.10 or newer).

### Changed

- UniversalAdmin 2.0 and newer installs this version on its own over 1.x if
  `update.auto-download` is on. Older ones only announce it: run
  `/admin update` once.
- `%universaladmin_staff_online%` and `%universaladmin_network_online%` are
  counted at most once a second, or as soon as somebody joins or leaves -
  a scoreboard for many players no longer checks every player's permission
  for each of them. `%universaladmin_online%` no longer checks permissions at
  all.
- Built against PlaceholderAPI 2.12.3.

### Fixed

- `muted`, `warnings` and `punishments` claimed "no" and "0" for players who
  are offline, although nothing is known about them there. They are empty
  now.

## [1.6.1] - 2026-10-28

### Fixed

- The check for a new enough UniversalAdmin compared against the version the
  extension was built with, not the one that runs - on an older
  UniversalAdmin it started anyway and failed later. It now reads the
  running version.

## [1.6.0] - 2026-10-28

### Changed

- Its own repository in the `universaladmin-mc` organization, released on
  its own.
- UniversalAdmin's update check covers it (UniversalAdmin 1.6 or newer): new
  versions are announced and, with `update.auto-download`, downloaded on
  their own.
- New icon.
