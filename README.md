# Parser

## Building

`./gradlew build` builds and tests everything. This needs JDK 17 or newer, but the resulting jars target Java 8.

`./gradlew integTest` runs the integration tests, which connect to an IRCd running in docker.

The build can also be included in another Gradle build as a submodule:

```groovy
include ':parser'
project(':parser').projectDir = file('modules/parser')
include ':parser:common', ':parser:irc'
```

## Publishing

GitHub Actions publishes to https://artifactory.dmdirc.com/. Pushes to master go to `snapshots`, tags go to `releases`.
Snapshots of each module are versioned using the last commit that changed that module, and releases use the tag for
every module. This needs the `REPOSILITE_USER` and `REPOSILITE_TOKEN` secrets.
