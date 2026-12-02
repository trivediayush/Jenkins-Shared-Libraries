import org.trivediayush.jenkins.SharedLibraryUtils

/** Build an image. Example: docker_build(image: 'acme/api:1.0', dockerfile: 'Dockerfile'). */
def call(Map config = [:]) {
    String image = config.image ? config.image.toString().trim() :
        "${SharedLibraryUtils.required(config, 'dockerHubUser')}/${SharedLibraryUtils.required(config, 'projectName')}:${SharedLibraryUtils.required(config, 'imageTag')}"
    String context = SharedLibraryUtils.optional(config, 'context', '.')
    List<String> command = ['docker', 'build']
    if (config.noCache == true) command << '--no-cache'
    if (config.dockerfile) command.addAll(['--file', config.dockerfile.toString()])
    (config.buildArgs ?: [:]).each { key, value ->
        command.addAll(['--build-arg', "${key}=${value}"])
    }
    command.addAll(['--tag', image, context])
    sh(script: command.collect { SharedLibraryUtils.shellQuote(it) }.join(' '))
}

def call(String projectName, String imageTag, String dockerHubUser) {
    call([projectName: projectName, imageTag: imageTag, dockerHubUser: dockerHubUser])
}
