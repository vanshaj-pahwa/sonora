// Fails the build when a screen uses a raw Material part, a typed colour, a corner radius or a font
// size instead of the shared ones in ui/component and ui/theme. The files that may use them, and
// why, are in ui-parts-allowed.txt.

abstract class CheckUiParts : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val allowed: RegularFileProperty

    @get:Internal
    abstract val root: DirectoryProperty

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val parts =
            (
                "AlertDialog BasicAlertDialog Dialog Popup DropdownMenu DropdownMenuItem ExposedDropdownMenu " +
                    "ExposedDropdownMenuBox ModalBottomSheet Button TextButton OutlinedButton FilledTonalButton " +
                    "ElevatedButton IconButton FilledIconButton FilledTonalIconButton OutlinedIconButton " +
                    "FloatingActionButton OutlinedTextField TextField BasicTextField Card ElevatedCard OutlinedCard " +
                    "FilterChip ElevatedFilterChip AssistChip SuggestionChip InputChip TopAppBar " +
                    "CenterAlignedTopAppBar LargeTopAppBar Switch RadioButton Checkbox Slider Snackbar SnackbarHost " +
                    "CircularProgressIndicator LinearProgressIndicator"
            ).split(" ")
        val rules =
            listOf(
                "Part" to Regex("(?<![\\w.])(${parts.joinToString("|")})\\s*[({]"),
                "Toast" to Regex("\\bToast\\.makeText|\\bshowToast\\s*\\("),
                "Icon" to Regex("androidx\\.compose\\.material\\.icons"),
                "Color" to
                    Regex("\\bColor\\((0x|\\s*\\d)|\\bColor\\.(Red|Blue|Green|Yellow|Cyan|Magenta|Gray|LightGray|DarkGray|White|Black)\\b"),
                "Radius" to Regex("RoundedCornerShape\\(\\s*[\\d.]"),
                "Font" to Regex("\\bfontSize\\s*=\\s*[\\d.]+\\.sp|\\bTextStyle\\("),
            )
        val exceptions =
            allowed.get().asFile.readLines().filter { it.isNotBlank() && !it.startsWith("#") }.associate { line ->
                val fields = line.split("|").map { it.trim() }
                require(fields.size == 3 && fields[2].isNotEmpty()) { "Write 'file | kinds | reason' in ui-parts-allowed.txt: $line" }
                fields[0] to fields[1].split(",").map { it.trim() }.toSet()
            }
        val base = root.get().asFile
        val found = mutableListOf<String>()
        val used = mutableSetOf<String>()
        sources.files.sorted().forEach { file ->
            val path = file.relativeTo(base).invariantSeparatorsPath
            val kinds = exceptions[path].orEmpty()
            val text = file.readText().replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)) { m -> "\n".repeat(m.value.count { it == '\n' }) }
            text.lines().forEachIndexed { index, raw ->
                val line = raw.replace(Regex("\"(?:[^\"\\\\]|\\\\.)*\""), "\"\"").substringBefore("//")
                if (line.trimStart().startsWith("import ") && "material.icons" !in line) return@forEachIndexed
                rules.filter { (_, rule) -> rule.containsMatchIn(line) }.forEach { (kind, _) ->
                    if (kind in kinds || "*" in kinds) used += path else found += "$path:${index + 1} $kind: ${raw.trim()}"
                }
            }
        }
        val stale = exceptions.keys - used
        report.get().asFile.writeText("${found.size} found\n" + found.joinToString("\n"))
        if (stale.isNotEmpty()) {
            throw GradleException("Remove from ui-parts-allowed.txt, nothing there needs it any more:\n" + stale.joinToString("\n"))
        }
        if (found.isNotEmpty()) {
            throw GradleException(
                "Use the shared parts in ui/component and ui/theme instead of these (${found.size}):\n" +
                    found.take(40).joinToString("\n") + "\nAll of them are in ${report.get().asFile}",
            )
        }
    }
}

val checkUiParts =
    tasks.register<CheckUiParts>("checkUiParts") {
        group = "verification"
        description = "Checks that screens use the shared UI parts."
        root.set(rootProject.layout.projectDirectory)
        sources.from(
            fileTree("src/commonMain/kotlin") {
                include("**/*.kt")
                // Generated vectors, which are drawn in black and tinted where they are used.
                exclude("**/ui/icon/**")
            },
            fileTree("src/androidMain/kotlin") { include("**/*.kt") },
            rootProject.fileTree("app/src/main") { include("**/*.kt") },
        )
        allowed.set(layout.projectDirectory.file("ui-parts-allowed.txt"))
        report.set(layout.buildDirectory.file("reports/ui-parts.txt"))
    }

tasks.matching { it.name == "check" || it.name == "compileAndroidMain" || it.name == "jvmTest" }.configureEach { dependsOn(checkUiParts) }
