import org.trivediayush.jenkins.SharedLibraryUtils

/**
 * Push an image using a Jenkins Username/Password credential.
 * Password is piped to docker login --password-stdin, never added to argv.
 */
def call(Map config = [:]) {
    String image = config.image ? config.image.toString().trim() :
        "${SharedLibraryUtils.required(config, 'dockerHubUser')}/${SharedLibraryUtils.required(config, 'projectName')}:${SharedLibraryUtils.required(config, 'imageTag')}"
    String credentialsId = SharedLibraryUtils.optional(config, 'credentialsId', 'docker')
    String registry = config.registry ? config.registry.toString().trim() : ''
    String registryArgument = registry ? " ${SharedLibraryUtils.shellQuote(registry)}" : ''

    withCredentials([usernamePassword(
        credentialsId: credentialsId,
        usernameVariable: 'DOCKER_REGISTRY_USERNAME',
        passwordVariable: 'DOCKER_REGISTRY_PASSWORD'
    )]) {
        sh(script: """#!/bin/sh
set +x
printf '%s' "\$DOCKER_REGISTRY_PASSWORD" | docker login --username "\$DOCKER_REGISTRY_USERNAME" --password-stdin${registryArgument}
""")
        sh(script: "docker push ${SharedLibraryUtils.shellQuote(image)}")
        if (config.logout != false) sh(script: "docker logout${registryArgument}")
    }
}

def call(String projectName, String imageTag, String dockerHubUser) {
    call([projectName: projectName, imageTag: imageTag, dockerHubUser: dockerHubUser])
}
