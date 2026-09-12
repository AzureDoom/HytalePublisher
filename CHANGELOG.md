v1.1.13

- Fixed Modifold and Modtale publishing could fail with obscure errors (e.g. Modifold's "Unexpected field" / Modtale's HTTP error body) when a project's changelog.md contained a semicolon.
- Added debug logging in Modifold publishing for the resolved game versions, their JSON-serialized form, and the configured/serialized loaders.
- Added debug logging in Modtale publishing for the resolved game version and each formatted dependency entry.