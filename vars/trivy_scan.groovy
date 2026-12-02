import org.trivediayush.jenkins.SharedLibraryUtils

/** Scan a workspace (default) or a container image with Trivy CLI. */
def call(Map config = [:]) {
    String scanType = SharedLibraryUtils.optional(config, 'scanType', 'fs')
    if (!(scanType in ['fs', 'image'])) throw new IllegalArgumentException("scanType must be 'fs' or 'image'")
    String target = config.target ? config.target.toString().trim() : (scanType == 'fs' ? '.' : '')
    if (!target) throw new IllegalArgumentException('target is required for an image scan')

    String severity = SharedLibraryUtils.optional(config, 'severity', 'HIGH,CRITICAL').toUpperCase()
    if (!(severity ==~ /(UNKNOWN|LOW|MEDIUM|HIGH|CRITICAL)(,(UNKNOWN|LOW|MEDIUM|HIGH|CRITICAL))*/)) {
        throw new IllegalArgumentException('severity must be a comma-separated list of UNKNOWN, LOW, MEDIUM, HIGH, or CRITICAL')
    }
    int exitCode = config.exitCode == null ? 1 : config.exitCode as int
    if (exitCode < 0 || exitCode > 255) throw new IllegalArgumentException('exitCode must be between 0 and 255')

    List<String> command = ['trivy', scanType, '--exit-code', exitCode.toString(), '--severity', severity]
    if (config.ignoreUnfixed == true) command << '--ignore-unfixed'
    if (config.format) command.addAll(['--format', config.format.toString()])
    if (config.output) command.addAll(['--output', config.output.toString()])
    command << target
    sh(script: command.collect { SharedLibraryUtils.shellQuote(it) }.join(' '))
}
