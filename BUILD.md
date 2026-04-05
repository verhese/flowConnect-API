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

## Build And Install To Local Repositories

Build and install to both:
- default Maven local repository (`~/.m2/repository`)
- custom local repository (`C:/sysdata/flow/maven`)

```powershell
mvn clean install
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
- If custom repository install fails: check write access to `C:/sysdata/flow/maven`.
