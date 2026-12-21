plugins {
    id("starter.android.feature")
    id("starter.android.screenshot")
}

android {
    namespace = "com.example.starter.feature.sample"
}

// Navigation libraries come from :core:navigation as `api`, so this file stays the same for
// every navigation library.
dependencies {
    testImplementation(project(":core:testing:jvm"))
    // FakeSampleRepository: tests run the real use cases on a fake repository instead of mocks.
    testImplementation(testFixtures(project(":domain")))
}
