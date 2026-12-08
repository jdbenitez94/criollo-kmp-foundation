package dev.jdbenitez94.criollo.conventions

import org.junit.jupiter.api.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

class ConventionFilesTest {
    @Test
    fun `when packaged editorconfig matches foundation style policy then passes`() {
        val text = ConventionFiles.read(ConventionFiles.Kind.EDITORCONFIG).decodeToString()
        assertContains(text, "ktlint_code_style = intellij_idea")
        assertContains(text, "max_line_length = 180")
        assertContains(text, "indent_size = 4")
        assertContains(text, "ij_kotlin_allow_trailing_comma = true")
    }

    @Test
    fun `when packaged detekt configs include compose saver naming then passes`() {
        val v1 = ConventionFiles.read(ConventionFiles.Kind.DETEKT_V1).decodeToString()
        val v2 = ConventionFiles.read(ConventionFiles.Kind.DETEKT_V2).decodeToString()
        assertContains(v1, "*Saver")
        assertContains(v2, "*Saver")
        assertContains(v1, "MatchingDeclarationName:")
        assertContains(v2, "MatchingDeclarationName:")
        assertContains(v1, "**/*.*.kt")
        assertContains(v2, "**/*.*.kt")
        assertTrue(v1.contains("active: true"))
        assertTrue(v2.contains("active: true"))
    }
}
