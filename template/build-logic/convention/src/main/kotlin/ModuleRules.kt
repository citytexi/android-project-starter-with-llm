/**
 * Module dependency allow-table, enforced at the Gradle level.
 *
 * Every configuration is checked except test configurations ([isTestConfiguration]), which is
 * how `:core:testing:*` stays usable from anywhere in tests.
 *
 * The allowed dependencies and the reasons are in `docs/architecture/module-structure.md`.
 * Change that table together with this code. Anything not listed is denied.
 *
 * Test fixtures (`testFixtures(project(...))`) may only be requested from test configurations,
 * whatever the table says, because fixtures must not ship in a main classpath.
 */
object ModuleRules {
    private val FEATURE_ALLOWED = setOf(
        ":domain",
        ":core:designsystem",
        ":core:ui",
        ":core:navigation",
        ":core:common",
    )
    private val DOMAIN_ALLOWED = setOf(":core:common")
    private val UI_CORES = setOf(":core:designsystem", ":core:ui", ":core:navigation")
    private val UI_CORE_ALLOWED = UI_CORES + ":core:common"
    private val DATA_ALLOWED = setOf(
        ":domain",
        ":core:network",
        ":core:database",
        ":core:datastore",
        ":core:common",
    )

    fun isAllowed(from: String, to: String): Boolean = when {
        from == to -> true
        from == ":app" -> true
        from.isUnder(":feature") -> to in FEATURE_ALLOWED
        from == ":app-preview" -> to in UI_CORE_ALLOWED
        from == ":domain" -> to in DOMAIN_ALLOWED
        from == ":data" -> to in DATA_ALLOWED
        from.isUnder(":core:testing") -> to.isUnder(":core")
        from == ":core:ui" -> to in UI_CORE_ALLOWED && to != ":core:designsystem"
        from in UI_CORES -> to in UI_CORE_ALLOWED
        from.isUnder(":core") -> to.isUnder(":core") && !to.isUnder(":core:testing")
        else -> false
    }

    /** Name words that mark a test configuration: `test`, `Test`, `tests`, `Tests`. */
    private val TEST_WORDS = setOf("test", "tests")

    /**
     * True for configurations that only feed tests: `testImplementation`, `androidTestApi`,
     * `testFixturesImplementation`, `debugUnitTestCompileClasspath`, `kspTest`,
     * `testDebugImplementation`, ... The name is split into camel-case words and one word must be
     * exactly `test`/`Test`(`s`). `latestImplementation` or `contestApi` are therefore checked.
     */
    fun isTestConfiguration(name: String): Boolean =
        name
            .split(Regex("(?<=[a-z0-9])(?=[A-Z])|[^A-Za-z0-9]+"))
            .any { it.lowercase() in TEST_WORDS }

    /**
     * True for the capability Gradle's `java-test-fixtures` plugin publishes: `<module>-test-fixtures`.
     * `testFixtures(project(":domain"))` requests it.
     */
    fun isTestFixturesCapability(capabilityName: String): Boolean = capabilityName.endsWith("-test-fixtures")

    private fun String.isUnder(parent: String): Boolean = startsWith("$parent:")
}
