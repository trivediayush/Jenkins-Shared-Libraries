import org.trivediayush.jenkins.SharedLibraryUtils

/**
 * Run Docker Compose v2. Default is a non-disruptive up -d; use action: 'down'
 * explicitly when stopping the stack is intended.
 */
def call(Map config = [:]) {
    String action = SharedLibraryUtils.optional(config, 'action', 'up')
    if (!(action in ['up', 'down', 'restart', 'config'])) {
        throw new IllegalArgumentException("Unsupported Docker Compose action: ${action}")
    }
    List<String> command = ['docker', 'compose']
    if (config.composeFile) command.addAll(['--file', config.composeFile.toString()])
    if (config.projectName) command.addAll(['--project-name', config.projectName.toString()])
    if (action == 'up') {
        command << 'up'
        if (config.detach != false) command << '--detach'
        if (config.removeOrphans != false) command << '--remove-orphans'
    } else if (action == 'down') {
        command << 'down'
        if (config.removeVolumes == true) command << '--volumes'
    } else {
        command << action
    }
    sh(script: command.collect { SharedLibraryUtils.shellQuote(it) }.join(' '))
}

def call() {
    call([:])
}
