/**
 * Wait for the quality gate. A non-OK gate fails the pipeline by default.
 * Requires SonarQube analysis earlier in this pipeline execution.
 */
def call(Map config = [:]) {
    int timeoutMinutes = (config.timeoutMinutes ?: 5) as int
    if (timeoutMinutes < 1) throw new IllegalArgumentException('timeoutMinutes must be at least 1')
    boolean abortPipeline = config.abortPipeline == null ? true : config.abortPipeline as boolean
    def qualityGate
    timeout(time: timeoutMinutes, unit: 'MINUTES') {
        qualityGate = waitForQualityGate(abortPipeline: abortPipeline)
    }
    if (qualityGate?.status) echo "SonarQube quality gate: ${qualityGate.status}"
    return qualityGate
}

def call() {
    call([:])
}
