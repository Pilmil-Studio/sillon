package fr.pilmil.sillon

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * Contrôle la couverture de tous les fichiers XML de traduction (composeResources et app/src/main/res)
 * sur les 6 langues : fr (défaut), en, de, es, it et nl.
 */
class MultilingualResourcesCoverageTest {
    private val dirs = listOf("values", "values-en", "values-de", "values-es", "values-it", "values-nl")
    private val marker = Regex("%(\\d+\\$)?[sdf]")

    private fun findRoot(relative: String, fallback: String? = null): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val candidate = File(dir, relative)
            if (candidate.isDirectory) return candidate
            if (fallback != null) {
                val local = File(dir, fallback)
                if (local.isDirectory && File(local, "values/strings.xml").isFile) return local
            }
            dir = dir.parentFile
        }
        error("Introuvable : $relative")
    }

    private fun parseXmlFile(file: File): Map<String, Set<String>> {
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        val result = mutableMapOf<String, Set<String>>()
        val nodes = root.childNodes
        for (i in 0 until nodes.length) {
            val node = nodes.item(i) as? Element ?: continue
            if (node.getAttribute("translatable") == "false") continue
            val key = "${node.tagName}:${node.getAttribute("name")}"
            assertTrue("Clé en double $key dans $file", key !in result)
            val markers = marker.findAll(node.textContent).map { it.value }.toMutableSet()
            if (node.tagName == "string") {
                assertTrue("Chaîne vide pour $key dans $file", node.textContent.trim().isNotEmpty())
            } else if (node.tagName == "string-array") {
                val items = node.getElementsByTagName("item")
                assertTrue("Tableau vide pour $key dans $file", items.length > 0)
                markers += "items=${items.length}"
            } else if (node.tagName == "plurals") {
                val items = node.getElementsByTagName("item")
                assertTrue("Plurals vide pour $key dans $file", items.length > 0)
                val quantities = (0 until items.length).mapNotNull { (items.item(it) as? Element)?.getAttribute("quantity") }
                assertTrue("quantity='one' manquant pour $key dans $file", "one" in quantities)
                assertTrue("quantity='other' manquant pour $key dans $file", "other" in quantities)
            }
            result[key] = markers
        }
        return result
    }

    private fun checkTree(root: File) {
        val refFiles = File(root, dirs.first()).listFiles { f ->
            f.isFile && f.extension == "xml" && f.name.startsWith("strings")
        }
            ?.map { it.name }
            ?.sorted()
            .orEmpty()
        assertTrue("Aucun XML de référence dans $root/${dirs.first()}", refFiles.isNotEmpty())
        for (fileName in refFiles) {
            val reference = parseXmlFile(File(root, "${dirs.first()}/$fileName"))
            for (dir in dirs.drop(1)) {
                val targetFile = File(root, "$dir/$fileName")
                assertTrue("Fichier manquant : $targetFile", targetFile.isFile)
                val translated = parseXmlFile(targetFile)
                assertEquals("Clés divergentes dans $dir/$fileName", reference.keys, translated.keys)
                for ((key, markers) in reference) {
                    assertEquals("Marqueurs divergents pour $key dans $dir/$fileName", markers, translated[key])
                }
            }
        }
    }

    @Test
    fun sharedComposeResourcesCoverAllSixLanguages() {
        checkTree(findRoot("shared/src/commonMain/composeResources"))
    }

    @Test
    fun androidAppResourcesCoverAllSixLanguages() {
        checkTree(findRoot("app/src/main/res", fallback = "src/main/res"))
    }
}
