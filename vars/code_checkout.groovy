import org.trivediayush.jenkins.SharedLibraryUtils

/** Checkout a Git repository. Prefer the named-map form in new Jenkinsfiles. */
def call(Map config = [:]) {
    String url = SharedLibraryUtils.required(config, 'url')
    String branch = SharedLibraryUtils.optional(config, 'branch', 'main')
    Map options = [url: url, branch: branch]
    if (config.credentialsId) options.credentialsId = config.credentialsId.toString()
    if (config.changelog != null) options.changelog = config.changelog as boolean
    if (config.poll != null) options.poll = config.poll as boolean
    git(options)
}

def call(String gitUrl, String gitBranch) {
    call([url: gitUrl, branch: gitBranch])
}
