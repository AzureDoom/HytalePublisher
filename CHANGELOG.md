v1.1.14

- Updated `publishAll` to continue publishing to all enabled platforms even if one or more publishing tasks fail.
- Preserved Gradle's failure reporting and non-zero exit code when publishing partially fails, ensuring CI/CD pipelines can still detect unsuccessful releases.
- Updated the README to document partial publishing behavior and failure handling.