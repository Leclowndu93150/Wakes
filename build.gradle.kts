plugins {
    id("dev.prism")
}

group = "com.leclowndu93150"
version = "1.4.2"

prism {
    curseMaven()
    modrinthMaven()
    maven("Prism", "https://maven.leclowndu93150.dev/releases")
    maven("Valkyrien Skies", "https://maven.valkyrienskies.org")
    maven("Sable Companion", "https://maven.ryanhcode.dev/releases")

    metadata {
        modId = "wakes"
        name = "Wakes"
        description = "Wakes aims to add simple wakes that fit the spirit of vanilla"
        license = "MIT"
        author("Leclowndu93150")
    }

    version("1.20.1") {
        parchmentMinecraftVersion = "1.20.1"
        parchmentMappingsVersion = "2023.09.03"

        publishingDependencies {
            optional("valkyrien-skies")
            optional("alekiships")
            optional("fish-n-ships")
        }

        forge {
            loaderVersion = "47.3.0"

            dependencies {
                modCompileOnly("curse.maven:oculus-581495:6020952")
                modCompileOnly("curse.maven:embeddium-908741:5681725")
                modRuntimeOnly("curse.maven:embeddium-908741:5681725")
                modRuntimeOnly("curse.maven:oculus-581495:6020952")
                modCompileOnly("curse.maven:valkyrien-skies-258371:7377431")
                modImplementation("curse.maven:kotlin-for-forge-351264:5402061")
                modImplementation("curse.maven:alekiships-1068445:5963449")
                compileOnly("org.joml:joml-primitives:1.10.0")
            }

            rawProject(Action {
                dependencies {
                    add("compileOnly", "org.valkyrienskies:valkyrienskies-120-forge:2.4.0") {
                        exclude(group = "com.simibubi")
                        exclude(group = "dev.engine-room")
                        exclude(group = "com.jozufozu")
                    }
                    add("compileOnly", "org.valkyrienskies.core:api:1.1.0+e26d9059c0") {
                        exclude(group = "org.joml")
                    }
                    add("compileOnly", "org.valkyrienskies.core:api-game:1.1.0+e26d9059c0") {
                        exclude(group = "org.joml")
                    }
                    add("compileOnly", "org.valkyrienskies.core:util:1.1.0+e26d9059c0") {
                        exclude(group = "org.joml")
                    }
                }
            })
        }
    }

    version("1.21.1") {
        parchmentMinecraftVersion = "1.21.4"
        parchmentMappingsVersion = "2025.02.16"


        publishingDependencies {
            optional("sable")
            optional("create-aeronautics")
            optional("create")
            optional("fish-n-ships")
        }

        neoforge {
            loaderVersion = "21.1.230"

            dependencies {
                compileOnly("curse.maven:irisshaders-455508:6213632")
                implementation("curse.maven:sodium-394468:6211307")
                runtimeOnly("curse.maven:irisshaders-455508:6213632")
                compileOnly("curse.maven:sable-1312371:8007005")
                runtimeOnly("curse.maven:sable-1312371:8007005")
                compileOnly("dev.ryanhcode.sable-companion:sable-companion-common-1.21.1:1.6.0")
                runtimeOnly("maven.modrinth:create-aeronautics:1.2.1+mc1.21.1")
                compileOnly("curse.maven:create-328085:7963363")
                runtimeOnly("curse.maven:create-328085:7963363")
            }
        }
    }

    version("26.1.2") {
        publishingDependencies {
            requires("baguettelib")
            optional("forge-config-api-port")
            optional("modmenu")
            optional("fish-n-ships")
        }

        common {
            dependencies {
                compileOnly("maven.modrinth:forge-config-api-port:jUe0ucoE")
                compileOnly("curse.maven:baguettelib-1264423:8010960")
                compileOnly("curse.maven:irisshaders-455508:8571919")
            }
        }

        fabric {
            loaderVersion = "0.19.3"
            fabricApi("0.152.1+26.1.2")

            dependencies {
                modImplementation("maven.modrinth:forge-config-api-port:jUe0ucoE")
                modImplementation("curse.maven:baguettelib-1264423:8010960")
                modImplementation("maven.modrinth:modmenu:p7gjPPpV")
                modRuntimeOnly("curse.maven:sodium-394468:8396480")
                modRuntimeOnly("curse.maven:irisshaders-455508:8571919")
            }
        }

        neoforge {
            loaderVersion = "26.1.2.54-beta"

            dependencies {
                implementation("com.leclowndu93150.baguettelib:baguettelib-26.1.2-neoforge:2.0.4")
                modRuntimeOnly("curse.maven:sodium-394468:8396481")
                modRuntimeOnly("curse.maven:irisshaders-455508:8571918")
            }
        }
    }

    version("26.2") {
        publishingDependencies {
            requires("baguettelib")
            optional("forge-config-api-port")
            optional("modmenu")
            optional("fish-n-ships")
        }

        common {
            dependencies {
                compileOnly("maven.modrinth:forge-config-api-port:86ROVP2H")
                compileOnly("maven.modrinth:baguettelib:2eXYouke")
                compileOnly("curse.maven:irisshaders-455508:8396841")
            }
        }

        fabric {
            loaderVersion = "0.19.3"
            fabricApi("0.152.2+26.2")

            dependencies {
                modImplementation("maven.modrinth:forge-config-api-port:86ROVP2H")
                modImplementation("maven.modrinth:baguettelib:2eXYouke")
                modImplementation("maven.modrinth:modmenu:TLnEHUyx")
                modRuntimeOnly("curse.maven:sodium-394468:8396428")
                modRuntimeOnly("curse.maven:irisshaders-455508:8396841")
            }
        }

        neoforge {
            loaderVersion = "26.2.0.3-beta"

            dependencies {
                modImplementation("maven.modrinth:baguettelib:h4oVSDVz")
                modRuntimeOnly("curse.maven:sodium-394468:8396429")
                modRuntimeOnly("curse.maven:irisshaders-455508:8396844")
            }
        }
    }

    version("26.3") {
        publishingDependencies {
            requires("baguettelib")
            optional("forge-config-api-port")
            optional("modmenu")
            optional("fish-n-ships")
        }

        common {
            dependencies {
                compileOnly("curse.maven:forge-config-api-port-547434:8938808")
                compileOnly("curse.maven:baguettelib-1264423:8942776")
                compileOnly("curse.maven:irisshaders-455508:8888283")
            }
        }

        fabric {
            loaderVersion = "0.19.5"
            fabricApi("0.161.0+26.3")

            dependencies {
                modImplementation("curse.maven:forge-config-api-port-547434:8938808")
                modImplementation("curse.maven:baguettelib-1264423:8942776")
                modImplementation("curse.maven:modmenu-308702:8854511")
                modRuntimeOnly("curse.maven:sodium-394468:8888037")
                modRuntimeOnly("curse.maven:irisshaders-455508:8888283")
            }
        }

        neoforge {
            loaderVersion = "26.3.0.8-beta"

            dependencies {
                modImplementation("curse.maven:baguettelib-1264423:8942777")
                modRuntimeOnly("curse.maven:sodium-394468:8888038")
            }
        }
    }

    version("26.4") {
        minecraftVersions("26.4", "26.4.1")
        changelog = """
        Additions:
        - Added Minecraft 26.4 and 26.4.1
        - Added Fish N' Ships support: its boats, canoes, dinghies, sailboats, rafts and ships now leave wakes
        """.trimIndent()

        publishingDependencies {
            requires("baguettelib")
            optional("forge-config-api-port")
            optional("modmenu")
            optional("fish-n-ships")
        }

        common {
            dependencies {
                compileOnly("curse.maven:forge-config-api-port-547434:10245114")
                compileOnly("curse.maven:baguettelib-1264423:10406622")
                compileOnly("curse.maven:irisshaders-455508:10391964")
            }
        }

        fabric {
            loaderVersion = "0.20.1"
            fabricApi("0.169.4+26.4")

            dependencies {
                modImplementation("curse.maven:forge-config-api-port-547434:10245114")
                modImplementation("curse.maven:baguettelib-1264423:10406622")
                modImplementation("curse.maven:modmenu-308702:10155875")
                modRuntimeOnly("curse.maven:sodium-394468:10150741")
                modRuntimeOnly("curse.maven:irisshaders-455508:10391964")
            }
        }

        neoforge {
            loaderVersion = "26.4.0.31-beta"

            dependencies {
                modImplementation("curse.maven:baguettelib-1264423:10406623")
                modRuntimeOnly("curse.maven:sodium-394468:10150780")
            }
        }
    }

    publishing {
        changelog = """
        Additions:
        - Added Fish N' Ships support: its boats, canoes, dinghies, sailboats, rafts and ships now leave wakes
        """.trimIndent()

        type = STABLE

        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = "1223529"
        }

        modrinth {
            accessToken = providers.environmentVariable("MODRINTH_TOKEN")
            projectId = "E0SdeAoH"
        }
    }
}
