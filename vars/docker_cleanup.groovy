import org.trivediayush.jenkins.SharedLibraryUtils

/** Remove a local image. Set ignoreMissing: true to tolerate an absent image. */
def call(Map config = [:]) {
    String image = config.image ? config.image.toString().trim() :
        "${SharedLibraryUtils.required(config, 'dockerHubUser')}/${SharedLibraryUtils.required(config, 'projectName')}:${SharedLibraryUtils.required(config, 'imageTag')}"
    int status = sh(script: "docker rmi ${SharedLibraryUtils.shellQuote(image)}", returnStatus: true)
    if (status != 0 && config.ignoreMissing != true) {
        error("Unable to remove Docker image: ${image} (exit code ${status})")
    }
    return status == 0
}

def call(String projectName, String imageTag, String dockerHubUser) {
    call([projectName: projectName, imageTag: imageTag, dockerHubUser: dockerHubUser])
}
