dependencies {
    implementation(rootProject.libs.inline.logger)
    api(platform(rootProject.libs.netty.bom))
    api(rootProject.libs.netty.buffer)
    api(rootProject.libs.netty.transport)
    api(projects.buffer)
    api(projects.compression)
    api(projects.crypto)
    api(projects.protocol)
    api(projects.protocol.osrs243.osrs243Model)
    api(projects.protocol.osrs243.osrs243Internal)
    api(projects.protocol.osrs243.osrs243Common)
    // Blocks whose Android layout has not been reverse engineered yet reuse the desktop encoders.
    api(projects.protocol.osrs243.osrs243Desktop)
}

mavenPublishing {
    pom {
        name = "RsProt OSRS 243 Android"
        description = "The Android (ENHANCED_ANDROID) module for revision 243 OldSchool RuneScape networking. " +
            "Partial: only the packets that have been reverse engineered are supported."
    }
}
