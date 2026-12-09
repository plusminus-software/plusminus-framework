# Plusminus Framework

Monorepo of the Plusminus libraries.

| Folder | What it is |
| --- | --- |
| [`plusminus-backend`](plusminus-backend) | Java libraries, one Maven reactor (`plusminus-backend/pom.xml`). Each module still inherits `software.plusminus:plusminus-parent`, which lives in its own repository. |

The `plusminus-backend/plusminus-*` folders were imported from the former `plusminus-software/plusminus-*` repositories with their full `main` history; their tags are prefixed with the source repository name (for example `plusminus-utils/1.0-SNAPSHOT-9979900`).

## Build

```bash
cd plusminus-backend
./mvnw -B verify
```

The [`plusminus-framework`](plusminus-backend/plusminus-framework) module is the batteries-included aggregate; see its README.
