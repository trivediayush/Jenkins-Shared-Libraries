import org.trivediayush.jenkins.SharedLibraryUtils

/** Run OWASP Dependency-Check; requires the Jenkins Dependency-Check plugin. */
def call(Map config = [:]) {
    String scanPath = SharedLibraryUtils.optional(config, 'scanPath', '.')
    String installation = SharedLibraryUtils.optional(config, 'installation', 'OWASP')
    String reportPattern = SharedLibraryUtils.optional(config, 'reportPattern', '**/dependency-check-report.xml')
    dependencyCheck(
        additionalArguments: "--scan ${SharedLibraryUtils.shellQuote(scanPath)}",
        odcInstallation: installation
    )
    if (config.publishReport != false) dependencyCheckPublisher(pattern: reportPattern)
}

def call() {
    call([:])
}
