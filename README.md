# Keycloak UID Protocol Mapper

A Keycloak OpenID Connect protocol mapper that assigns each user a numeric Linux UID and adds it to the user's access token. The UID is assigned the first time a token is issued for that user and is persisted on the user.

## Requirements

- Keycloak 26.8.x
- Java 21 to build the provider

## Build

```sh
mvn -B package
```

The provider JAR is created at `target/uidspi-1.0-SNAPSHOT.jar`.

## Install

Copy the JAR into Keycloak's `providers` directory, then rebuild the Keycloak installation and restart it:

```sh
cp target/uidspi-1.0-SNAPSHOT.jar "$KEYCLOAK_HOME/providers/"
"$KEYCLOAK_HOME/bin/kc.sh" build
```

For a container image, copy the JAR to `/opt/keycloak/providers/` and run `/opt/keycloak/bin/kc.sh build` while building the image.

## Configure the mapper

In the Keycloak Admin Console, open the client or client scope where the claim should be added, create a protocol mapper, and select **Assigns and persists unique Linux UIDs on user's first appearance.** Set the token claim name and enable inclusion in access tokens.

The UID counter starts at `100000` for each realm. The next UID is stored as the realm attribute `de.fh-swf.uidspi.nextUID`; each assigned UID is stored on the user as `de.fh-swf.uidspi.linuxUID`.

UID allocation is synchronized within a single Keycloak process. In a multi-node deployment, concurrent first-time token requests on different nodes may allocate the same UID; coordinate allocation externally if cluster-wide uniqueness is required.

## Releases

Releases are managed by [release-please](https://github.com/googleapis/release-please)
from Conventional Commits. Use `fix:` for fixes, `feat:` for features, and mark
breaking changes with `!` (for example, `feat!:`). Release-please opens or
updates release PRs on `master`; merging a release PR with a non-`SNAPSHOT`
version creates a GitHub release and publishes the versioned Maven artifact to
GitHub Packages. The Maven strategy may also open a separate PR that only bumps
the development version to `-SNAPSHOT`; that PR does not create a release.
Repository settings must allow GitHub Actions to create and approve pull
requests. The initial `1.0.1` release is explicitly configured; remove the
`release-as` override from `release-please-config.json` after it is published
so future releases are selected from Conventional Commits.
