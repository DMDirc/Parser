# Parser
[![Codacy Badge](https://api.codacy.com/project/badge/Grade/062d1bb47b1f48379600672155a70cf9)](https://www.codacy.com/app/DMDirc/Parser?utm_source=github.com&utm_medium=referral&utm_content=DMDirc/Parser&utm_campaign=badger)

## Building

`./gradlew build` builds and tests everything. This needs JDK 17 or newer, but the resulting jars target Java 8.

The build can also be included in another Gradle build as a submodule:

```groovy
include ':parser'
project(':parser').projectDir = file('modules/parser')
include ':parser:common', ':parser:irc'
```

## Publishing

GitHub Actions publishes to https://artifactory.dmdirc.com/. Pushes to master go to `snapshots`, tags go to `releases`.
All modules share one version, from `git describe --tags`. This needs the `REPOSILITE_USER` and `REPOSILITE_TOKEN` secrets.
