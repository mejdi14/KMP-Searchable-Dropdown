# Releasing

The library is published to Maven Central through the
[Central Portal](https://central.sonatype.com) by the `Publish to Maven Central` workflow.
iOS artifacts can only be built on macOS, so the workflow runs on a macOS runner.

## One-time setup

Add these repository secrets under **Settings → Secrets and variables → Actions**:

| Secret | Value |
|---|---|
| `MAVEN_CENTRAL_USERNAME` | Central Portal user token name |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal user token password |
| `GPG_PRIVATE_KEY` | Output of `gpg --armor --export-secret-keys <KEY_ID>` |
| `GPG_PASSPHRASE` | Passphrase of that key (leave empty if it has none) |

The public half of the signing key must be on a keyserver, for example
`gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>`.

Never commit keys or tokens. `*.gpg` files are ignored.

## Cutting a release

1. Update `VERSION_NAME` in `gradle.properties` and the version in the README install snippet.
2. Commit, then tag and push:
   ```bash
   git tag v2.0.0
   git push origin v2.0.0
   ```
3. The workflow runs the tests and uploads a signed deployment, using the tag (without the `v`) as the version.
4. In the Central Portal, open **Deployments**, check the validated deployment and press **Publish**.

The same tag also deploys the web sample to GitHub Pages.

## Publishing from a machine

```bash
./gradlew :searchableDropdown:publishToMavenLocal -PRELEASE_SIGNING_ENABLED=false
```

publishes an unsigned build to `~/.m2` for local testing. To upload to Central from a machine, set
`mavenCentralUsername`, `mavenCentralPassword` and either `signingInMemoryKey` or a `gpg` key in
`~/.gradle/gradle.properties`, then run `./gradlew :searchableDropdown:publishToMavenCentral`.
