import org.trivediayush.jenkins.SharedLibraryUtils

/** Run SonarScanner CLI in a configured SonarQube server environment. */
def call(Map config = [:]) {
    String serverName = SharedLibraryUtils.required(config, 'serverName')
    String projectKey = SharedLibraryUtils.required(config, 'projectKey')
    String projectName = SharedLibraryUtils.optional(config, 'projectName', projectKey)
    String scannerInstallation = SharedLibraryUtils.optional(config, 'scannerInstallation', 'SonarScanner')
    String sources = config.sources ? config.sources.toString() : '.'
    String scanner = "${tool(scannerInstallation)}/bin/sonar-scanner"
    List<String> arguments = [
        "-Dsonar.projectKey=${projectKey}",
        "-Dsonar.projectName=${projectName}",
        "-Dsonar.sources=${sources}"
    ]
    withSonarQubeEnv(serverName) {
        String command = ([scanner] + arguments).collect { SharedLibraryUtils.shellQuote(it) }.join(' ')
        sh(script: command)
    }
}

def call(String sonarQubeServer, String projectName, String projectKey) {
    call([serverName: sonarQubeServer, projectName: projectName, projectKey: projectKey])
}
