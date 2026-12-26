/*
 * SPDX-FileCopyrightText: 2025 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

plugins {
    `kotlin-dsl`
}

repositories {
    // Prefer Maven Central for Kotlin artifacts; the Plugin Portal may proxy
    // these artifacts and can intermittently return incomplete metadata.
    mavenCentral()
    gradlePluginPortal()
}
