# Changelog

## 0.1.1

- Release qualified unstable, testing and stable source from their matching branches; preserve existing version tags.
- Publish the library specification; the public API is unchanged.

## 0.1.0

- The repository, holding titles, parts and versions from folder and file names, `compareLoose`, and version detection from a game's files.
- `version`: `Version`, `compareLoose` and its parsing, migrated from lib-net, and `ReleaseSelection`: finding numbered
  releases and choosing one, shared with the updater (its regex keeps the updater's digit behaviour).
- The build and test CI: `./gradlew test apiCheck`, the public API dump, and CI that tags `v<lib.version>` on a green main.
