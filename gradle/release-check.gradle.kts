// Stops a release build while a line that is only there for testing is left anywhere in the project.
// Such a line ends with the marker below. To try a release build with test settings, add
// "-x checkNoTestLines".

abstract class CheckNoTestLines : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:Internal
    abstract val root: DirectoryProperty

    @TaskAction
    fun check() {
        // In two parts, or this file would find itself.
        val marks = listOf("TEST" + "ONLY", "debug." + "sonora.")
        val base = root.get().asFile
        val left =
            sources.files.sorted().flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    "${file.relativeTo(base).invariantSeparatorsPath}:${index + 1} ${line.trim()}".takeIf { marks.any { it in line } }
                }
            }
        if (left.isNotEmpty()) {
            throw GradleException("Remove the lines that are only for testing before a release (${left.size}):\n" + left.joinToString("\n"))
        }
    }
}

val checkNoTestLines =
    tasks.register<CheckNoTestLines>("checkNoTestLines") {
        group = "verification"
        description = "Checks that no line is left that is only for testing."
        root.set(layout.projectDirectory)
        sources.from(
            fileTree(layout.projectDirectory) {
                include("**/*.kt", "**/*.kts", "**/*.java", "**/*.xml", "**/*.properties", "**/*.pro", "**/*.toml", "**/*.yml")
                exclude("**/build/**", "**/.gradle/**", "**/.git/**", "**/.kotlin/**", "**/.idea/**", "docs/**", "local.properties", "keystore.properties")
            },
        )
    }

project(":app") {
    tasks.matching { it.name.startsWith("pre") && it.name.endsWith("ReleaseBuild") }.configureEach { dependsOn(checkNoTestLines) }
}
