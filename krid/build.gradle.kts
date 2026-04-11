plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.vanniktech.maven.publish") version "0.36.0"
}

android {
    namespace = "com.binayshaw7777.krid"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 24

        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            consumerProguardFiles("consumer-rules.pro")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    coreLibraryDesugaring(libs.android.desugar.jdk.libs)
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
}

mavenPublishing {
    coordinates(
        project.findProperty("GROUP") as String,
        project.findProperty("POM_ARTIFACT_ID") as String,
        project.findProperty("VERSION_NAME") as String
    )

    publishToMavenCentral()
    signAllPublications()

    configure(
        com.vanniktech.maven.publish.AndroidSingleVariantLibrary(
            variant = "release",
            sourcesJar = true,
            publishJavadocJar = true
        )
    )

    pom {
        name.set(project.findProperty("POM_NAME") as String)
        description.set(project.findProperty("POM_DESCRIPTION") as String)
        inceptionYear.set(project.findProperty("POM_INCEPTION_YEAR") as String)
        url.set(project.findProperty("POM_URL") as String)

        licenses {
            license {
                name.set(project.findProperty("POM_LICENSE_NAME") as String)
                url.set(project.findProperty("POM_LICENSE_URL") as String)
                distribution.set(project.findProperty("POM_LICENSE_DIST") as String)
            }
        }

        developers {
            developer {
                id.set(project.findProperty("POM_DEVELOPER_ID") as String)
                name.set(project.findProperty("POM_DEVELOPER_NAME") as String)
                email.set(project.findProperty("POM_DEVELOPER_EMAIL") as String)
            }
        }

        scm {
            url.set(project.findProperty("POM_SCM_URL") as String)
            connection.set(project.findProperty("POM_SCM_CONNECTION") as String)
            developerConnection.set(project.findProperty("POM_SCM_DEV_CONNECTION") as String)
        }
    }
}
