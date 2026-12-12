# Plusminus Framework

Monorepo of the Plusminus libraries. The Java code is one Maven reactor in `plusminus-backend/`.

## Build

- JDK 8. Use the wrapper in `plusminus-backend/`: `./mvnw verify`. On Windows set `git config core.longpaths true`.
- `S3FileServiceIntegrationTest` uses Testcontainers and needs a running Docker. A missing Docker is a failure to fix locally, not a reason to skip the test.

## Rules

- Never delete, disable or weaken a test to get a green build. Report a red build honestly.
- Every config property is prefixed with the owning module's name (`jwt.*`, `admin.*`, `authentication.*`). No `plusminus.*` prefix.
- Wire beans with Lombok constructors or an `@Autowired init()`. Implicit field injection (`plusminus-inject`) was removed; do not bring it back.
- `plusminus-backend/pom.xml` must keep inheriting `plusminus-parent`. Without it `deployAtEnd` uploads nothing and CI still goes green. It also keeps `maven.deploy.skip=true`: only the modules are published, never `plusminus-backend` itself.
- `plusminus-audit`, `-softdelete`, `-sync` and `-tenant` must stay compile-scope dependencies of `plusminus-framework`, because `AbstractEntity` carries their annotations. Test scope breaks compilation.
- `plusminus-softdelete` only filters reads. Do not implement delete-to-flag with a Spring AOP repository aspect (it breaks proxying of framework repositories); use Hibernate `@SQLDelete` and `@Where`.

## Repository

- `plusminus-parent` and `plusminus-configs` live in their own repository; modules use `plusminus-parent:1.7` from Maven Central.
- Merges to `main` are squash-only. Every push to `main` builds and tests the whole reactor, then deploys to Maven Central the SNAPSHOT artifacts of the modules changed since the last successful release run, plus the modules that depend on them. Do not merge broken work. A scheduled run on the 1st of every month, and any manual run, deploys every module, so no snapshot outlives Central's 90-day retention.
- The `deployed/main` tag marks the last successfully deployed commit, and the Release workflow moves it. Do not move or delete it by hand: without it the next push deploys every module.
- Module tags carry the source repository name as a prefix (for example `plusminus-utils/1.0-SNAPSHOT-9979900`).
