# Build Guide

This document explains how to build the Flow Connect API module.

For project overview and API usage examples, see [README.md](README.md).

## Prerequisites

- Java 25+ available on `PATH`
- Maven available on `PATH`

## Standard Build

Build the project JAR:

```powershell
mvn clean package
```

## Build And Install Locally

Install the artifact into the standard local Maven repository (`~/.m2/repository`):

```powershell
mvn clean install
```

Sibling projects (`flow-connect-s3`, `flow-connect-eongw`, ...) resolve
`com.flow.connect:flow-connect-api` from that local repository automatically,
with no custom `<repositories>` configuration. After changing the API, run
`mvn clean install` here before building the consuming projects.

The former shared file repository (`C:/sysdata/flow/maven`) is no longer written
or read by these projects.

## Publish To GitHub Packages

CI (`.github/workflows/maven.yml`) builds and tests every push/PR, and publishes
to GitHub Packages (`https://maven.pkg.github.com/verhese/flowConnect-API`) when:

- a version tag is pushed, for example
  ```powershell
  git tag 0.1.1
  git push origin 0.1.1
  ```
- the workflow is started manually with `publish` enabled

Published versions are immutable: bump `<version>` before publishing again.

### Consuming From Other Repositories

Consumer POMs declare the GitHub Packages repository (`id: github`,
`https://maven.pkg.github.com/verhese/*`):

- In GitHub Actions, `actions/setup-java` configures the `github` server with the
  workflow `GITHUB_TOKEN`. The consuming repository must be granted read access to
  the package (package settings → **Manage Actions access** → add repository).
- For local builds, add a `github` server with a classic PAT that has
  `read:packages` to `~/.m2/settings.xml`:

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>YOUR_PAT_WITH_read:packages</password>
    </server>
  </servers>
</settings>
```

## Build With Dependency Version Sync

Use this profile when you want to sync dependent projects under `C:/sysdata/flow/connect` to the current `flow-connect-api` version.

```powershell
mvn -Psync-flow-connect-version clean install
```

What the profile does:
- builds and installs `flow-connect-api`
- scans related projects for dependencies on `com.flow.connect:flow-connect-api`
- updates dependency versions (including property-based versions such as `${flow-connect.version}`)
- bumps the dependent project's own `<version>` only when a dependency update was applied

## Troubleshooting

- If Maven is not found: verify `mvn -v` works in your shell.
- If Java is not found: verify `java -version` and `javac -version`.
- If a consuming build cannot resolve `flow-connect-api`: run `mvn clean install` here, or configure GitHub Packages authentication as described above.
