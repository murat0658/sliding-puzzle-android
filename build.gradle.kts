plugins {
    id("com.android.application") version "8.7.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

/**
 * AGP's Unified Test Platform pulls older Netty / commons-io / protobuf on the
 * build-time test classpath (never shipped in the APK). Pin patched versions so
 * Dependabot / dependency-graph alerts clear.
 */
subprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            when {
                requested.group == "io.netty" -> {
                    useVersion("4.1.135.Final")
                    because("Patch AGP UTP transitive Netty CVEs (build-time only)")
                }
                requested.group == "commons-io" && requested.name == "commons-io" -> {
                    useVersion("2.18.0")
                    because("Patch AGP UTP transitive commons-io CVEs (build-time only)")
                }
                requested.group == "com.google.protobuf" && requested.name == "protobuf-java" -> {
                    useVersion("3.25.5")
                    because("Patch AGP UTP transitive protobuf-java CVEs (build-time only)")
                }
            }
        }
    }
}
