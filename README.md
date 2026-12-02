# Jenkins Shared Libraries

Reusable Jenkins Pipeline steps implemented as a **global shared library**. This library centralizes source-control, container, dependency-scanning, and code-quality operations.

## Layout

```text
.
├── src/org/trivediayush/jenkins/SharedLibraryUtils.groovy
└── vars/
    ├── code_checkout.groovy
    ├── docker_build.groovy
    ├── docker_cleanup.groovy
    ├── docker_compose.groovy
    ├── docker_push.groovy
    ├── owasp_dependency.groovy
    ├── sonarqube_analysis.groovy
    ├── sonarqube_code_quality.groovy
    └── trivy_scan.groovy
```

Scripts in `vars/` become callable Pipeline steps. Reusable pipeline-independent helpers live under `src/`.

## Jenkins configuration

1. Open **Manage Jenkins → System → Global Pipeline Libraries**.
2. Add a library named `jenkins-shared-library` (or use your chosen name).
3. Configure the Git repository URL, SCM credentials if required, and default version (prefer a reviewed release tag for production).
4. Configure required plugins and tool installations listed below.

Load it in a Jenkinsfile:

```groovy
@Library('jenkins-shared-library') _

pipeline {
    agent any
    stages {
        stage('Checkout') {
            steps {
                code_checkout(
                    url: 'https://github.com/example/orders-api.git',
                    branch: 'main',
                    credentialsId: 'github-readonly'
                )
            }
        }
        stage('Build') {
            steps {
                docker_build(image: "example/orders-api:${BUILD_NUMBER}", dockerfile: 'Dockerfile')
            }
        }
        stage('Scan') {
            steps {
                trivy_scan(scanType: 'fs', severity: 'HIGH,CRITICAL')
            }
        }
    }
}
```

## Available steps

| Step | Purpose | Key parameters |
|---|---|---|
| `code_checkout` | Checkout Git | `url` (required), `branch` (default `main`), `credentialsId` |
| `docker_build` | Build image | `image` or `projectName` + `imageTag` + `dockerHubUser`; `context`, `dockerfile`, `noCache`, `buildArgs` |
| `docker_push` | Registry login and push | `image` or legacy image fields, `credentialsId` (default `docker`), `registry` |
| `docker_cleanup` | Remove local image | `image`, optional `ignoreMissing` |
| `docker_compose` | Compose v2 operations | `action`: `up` (default), `down`, `restart`, `config`; `composeFile`, `projectName` |
| `owasp_dependency` | Dependency-Check scan and report | `scanPath`, `installation` (default `OWASP`), `reportPattern` |
| `sonarqube_analysis` | Run SonarScanner | `serverName`, `projectKey`, optional `projectName`, `scannerInstallation` |
| `sonarqube_code_quality` | Wait for quality gate | `timeoutMinutes` (default 5), `abortPipeline` (default true) |
| `trivy_scan` | Filesystem or image scan | `scanType` (default `fs`), `target`, `severity` (default `HIGH,CRITICAL`), `exitCode` (default 1) |

### Examples

```groovy
docker_build(image: 'example/api:1.2.0', dockerfile: 'Dockerfile')
docker_push(image: 'example/api:1.2.0', credentialsId: 'dockerhub')
docker_cleanup(image: 'example/api:1.2.0')
docker_compose(action: 'up', composeFile: 'compose.yaml')
docker_compose(action: 'down') // explicitly stops services
owasp_dependency(scanPath: '.', installation: 'OWASP')
sonarqube_analysis(
    serverName: 'SonarQube',
    scannerInstallation: 'SonarScanner',
    projectKey: 'orders-api',
    projectName: 'Orders API',
    sources: 'src'
)
sonarqube_code_quality(timeoutMinutes: 5, abortPipeline: true)
trivy_scan(scanType: 'image', target: 'example/api:1.2.0')
```

## Requirements

- Jenkins Pipeline and Shared Libraries support.
- Linux agent with the relevant CLI tools installed.
- Docker Engine and Docker Compose v2 for container steps.
- Jenkins Git plugin for checkout.
- Credentials plugin for authenticated Docker pushes.
- OWASP Dependency-Check plugin and configured installation for `owasp_dependency`.
- SonarQube Scanner for Jenkins plugin, configured server and scanner tool for SonarQube steps.
- Trivy CLI for `trivy_scan`.

Install only the plugins and tools needed by the steps you use.

## Security and operational behavior

- Use Jenkins Credentials; never hardcode passwords, tokens, or private keys.
- Shell arguments are quoted before execution. Validate inputs in the calling application as well.
- Docker login uses `--password-stdin`; credentials are not embedded in the command string.
- Do not pass secrets through Docker build arguments.
- Use narrowly scoped SCM and registry credentials.
- The default Compose action is `up -d --remove-orphans`; it no longer tears down a running stack first. Removing volumes requires explicit `removeVolumes: true` with `action: 'down'`.
- SonarQube quality-gate failures fail the pipeline by default.
- Trivy fails on HIGH and CRITICAL findings by default. Tune this policy for the project; a scan is not a security guarantee.
- Prefer pinned shared-library release tags over a moving branch in production.

## Compatibility

The previous positional signatures remain available for checkout, Docker build/push/cleanup, and SonarQube analysis. New Jenkinsfiles should use named maps for clarity.
