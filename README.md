# Jenkins Shared Libraries

A collection of reusable Groovy components for Jenkins Shared Libraries, intended to centralize pipeline logic and reduce duplication across Jenkins jobs.

## Why shared libraries?

Jenkins Shared Libraries let teams move repeated pipeline steps into reusable code. A centrally maintained library can make pipelines easier to read, maintain, and standardize.

## Technology

- **Jenkins** — CI/CD automation
- **Groovy** — shared-library implementation language
- **Jenkins Pipeline** — pipeline orchestration

## Typical integration

A Jenkinsfile can load a configured shared library and call its documented steps:

```groovy
@Library('your-library-name') _

// Invoke the steps exposed by this library.
// Refer to the source and library configuration for exact names and arguments.
```

## Repository guide

Before adopting a shared step:

1. Review the Groovy implementation and its expected arguments.
2. Check any required Jenkins plugins, credentials, and environment variables.
3. Confirm the library is configured in Jenkins under the appropriate Global Pipeline Libraries settings.
4. Test changes in a non-production pipeline before wider use.

## Scope

This repository contains reusable Jenkins pipeline logic. The exact available steps, parameters, and dependencies are defined by the Groovy source in this repository.
