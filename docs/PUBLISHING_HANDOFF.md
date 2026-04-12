# JitPack Handoff

This file covers the JitPack-first release path for `Krid`.

## Current Strategy

Use JitPack as the first public distribution path for the `:krid` Android library.

This keeps the release process lightweight:
- public GitHub repository
- tagged release
- reproducible Gradle build
- no credential-based artifact upload step

## Repo Checklist

1. keep `:krid` publishable with `maven-publish`
2. keep `jitpack.yml` pinned to Java 17
3. verify `:krid:publishToMavenLocal`
4. create and push a release tag
5. trigger and verify the JitPack build
6. publish the dependency instructions

## Codex Work

Codex can do all repo-side work:
1. keep the `:krid` publication config healthy
2. keep `jitpack.yml` aligned with AGP and Kotlin requirements
3. run local Gradle verification
4. update docs and dependency examples
5. prepare the exact tag and release steps

## What You Need To Do

These steps require your GitHub account:

### 1. Commit the JitPack-ready changes

Commit the current repo state once you are satisfied with the JitPack setup.

### 2. Push the branch to GitHub

Push the latest branch state to:

`https://github.com/binayshaw7777/Krid`

### 3. Create a Git tag

Recommended first tag:

`v0.1.0`

### 4. Push the tag

Push the release tag to GitHub.

### 5. Trigger JitPack

Open:

`https://jitpack.io/#binayshaw7777/Krid`

Ask JitPack to build the chosen tag.

### 6. Verify the dependency coordinates

For a multi-module GitHub repo, the expected shape is:

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.github.binayshaw7777.Krid:krid:v0.1.0")
}
```

If JitPack resolves the artifact differently, use the coordinates shown on the JitPack page for the successful build.

## Local Verification Command

This is the main repo-side check before tagging:

```powershell
.\gradlew.bat :krid:publishToMavenLocal
```

## Troubleshooting Notes

- JitPack needs the repo to be public.
- Android builds on JitPack usually need an explicit Java version, which is why this repo uses `jitpack.yml`.
- If the build fails, check the JitPack build log first. Most failures are Gradle, JDK, or Android SDK setup issues.
- If the artifact coordinates are not what we expect, verify the generated publication name and the module path shown in the JitPack build page.
