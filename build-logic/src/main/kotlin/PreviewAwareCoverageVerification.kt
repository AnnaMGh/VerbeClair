import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.w3c.dom.Element
import org.w3c.dom.Node
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Fails when the line coverage in a JaCoCo XML report is below the module's floor, counting only the code that
 * ships. A `@Preview` function is developer tooling and no test runs it, so its lines are left out: every method
 * whose name contains `Preview`, and every class the compiler made for a preview (its name after the first `$`
 * contains `Preview`, such as `ScreenKt$TerminerLightPreview$1`).
 *
 * JaCoCo can only exclude whole classes, and a preview sits in the same class as its screen (the file has to hold
 * both), so this reads the per-method counters of the report instead.
 */
abstract class PreviewAwareCoverageVerification : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val report: RegularFileProperty

    /** Minimum line coverage, in whole percent. */
    @get:Input
    abstract val minimumPercent: Property<Int>

    @TaskAction
    fun verify() {
        val root = parse(report.get().asFile).documentElement
        var covered = 0L
        var missed = 0L
        var skipped = 0L
        for (counter in root.childElements("counter").filter { it.getAttribute("type") == LINE }) {
            covered += counter.getAttribute("covered").toLong()
            missed += counter.getAttribute("missed").toLong()
        }
        for (previewLines in previewCounters(root)) {
            covered -= previewLines.covered
            missed -= previewLines.missed
            skipped += previewLines.covered + previewLines.missed
        }
        val total = covered + missed
        val minimum = minimumPercent.get()
        logger.lifecycle("Line coverage: $covered of $total lines, without $skipped preview lines.")
        if (total > 0 && covered * PERCENT < minimum.toLong() * total) {
            val ratio = covered.toDouble() / total
            throw GradleException(
                "Rule violated for bundle ${root.getAttribute("name")}: lines covered ratio is " +
                    "${"%.2f".format(ratio)}, but expected minimum is ${"%.2f".format(minimum / PERCENT.toDouble())}",
            )
        }
    }

    private class Lines(val covered: Long, val missed: Long)

    private fun previewCounters(root: Element): List<Lines> =
        root.childElements("package").flatMap { pkg ->
            pkg.childElements("class").flatMap { cls ->
                if (cls.getAttribute("name").isPreviewClass()) {
                    listOfNotNull(cls.lines())
                } else {
                    cls
                        .childElements("method")
                        .filter { it.getAttribute("name").contains(PREVIEW) }
                        .mapNotNull { it.lines() }
                }
            }
        }

    private fun String.isPreviewClass() = substringAfter('$', "").contains(PREVIEW)

    private fun Element.lines(): Lines? =
        childElements("counter")
            .firstOrNull { it.getAttribute("type") == LINE }
            ?.let { Lines(it.getAttribute("covered").toLong(), it.getAttribute("missed").toLong()) }

    private fun Element.childElements(name: String): List<Element> =
        (0 until childNodes.length)
            .map { childNodes.item(it) }
            .filter { it.nodeType == Node.ELEMENT_NODE && it.nodeName == name }
            .map { it as Element }

    private fun parse(file: java.io.File) =
        DocumentBuilderFactory
            .newInstance()
            .apply {
                // The report names a DTD that is not shipped next to it.
                setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            }.newDocumentBuilder()
            .parse(file)

    private companion object {
        const val LINE = "LINE"
        const val PREVIEW = "Preview"
        const val PERCENT = 100
    }
}
