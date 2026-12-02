package org.trivediayush.jenkins

/** Pipeline-independent helpers shared by the global vars steps. */
class SharedLibraryUtils implements Serializable {
    static String shellQuote(Object value) {
        String text = value == null ? '' : value.toString()
        return "'" + text.replace("'", "'\"'\"'") + "'"
    }

    static String required(Map config, String key) {
        Object value = config[key]
        if (value == null || value.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("Missing required parameter: ${key}")
        }
        return value.toString().trim()
    }

    static String optional(Map config, String key, String fallback) {
        Object value = config[key]
        return value == null || value.toString().trim().isEmpty() ? fallback : value.toString().trim()
    }
}
