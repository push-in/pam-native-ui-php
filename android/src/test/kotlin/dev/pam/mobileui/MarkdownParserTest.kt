package dev.pam.mobileui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {
    @Test
    fun parsesBlocksAndNestedInlineStylesIntoOneIntrinsicDocument() {
        val document = MarkdownParser.parse(
            """
            # PAM Native
            - **Fast** and _native_
            > Runs on Android
            ```php
            echo 'PAM';
            ```
            [Docs](https://example.com)
            """.trimIndent(),
        )

        assertEquals(
            "PAM Native\n• Fast and native\nRuns on Android\necho 'PAM';\nDocs",
            document.text,
        )
        assertTrue(document.spans.any { it.kind == MarkdownSpanKind.HEADING })
        assertTrue(document.spans.any { it.kind == MarkdownSpanKind.LIST })
        assertTrue(document.spans.any { it.kind == MarkdownSpanKind.BOLD })
        assertTrue(document.spans.any { it.kind == MarkdownSpanKind.ITALIC })
        assertTrue(document.spans.any { it.kind == MarkdownSpanKind.QUOTE })
        assertTrue(document.spans.any { it.kind == MarkdownSpanKind.CODE_BLOCK })
        assertTrue(
            document.spans.any {
                it.kind == MarkdownSpanKind.LINK
                    && it.value == "https://example.com"
            },
        )
    }

    @Test
    fun refusesExecutableOrMalformedLinkSchemes() {
        val document = MarkdownParser.parse(
            "[safe](mailto:hello@example.com) [unsafe](javascript:alert(1))",
        )

        assertTrue(
            document.spans.any {
                it.kind == MarkdownSpanKind.LINK
                    && it.value == "mailto:hello@example.com"
            },
        )
        assertFalse(document.spans.any { it.value.startsWith("javascript:") })
        assertTrue(document.text.contains("[unsafe](javascript:alert(1))"))
    }

    @Test
    fun removesTemplateIndentationBeforeLayingOutMarkdown() {
        val document = MarkdownParser.parse(
            """

                    ## PAM Native

                    **Markdown**, `inline code`, lists and
                    [safe links](https://example.com)
            """,
        )

        assertEquals(
            "PAM Native\n\nMarkdown, inline code, lists and\nsafe links",
            document.text,
        )
        assertFalse(document.text.lineSequence().any { it.startsWith(' ') })
    }

    @Test
    fun removesContinuationIndentAddedByPamTemplates() {
        val document = MarkdownParser.parse(
            "## PAM Native\n\n" +
                "                                    **Markdown**, `inline code`, lists and\n" +
                "                                    [safe links](https://example.com)\n" +
                "                                    render in one text view.",
        )

        assertEquals(
            "PAM Native\n\nMarkdown, inline code, lists and\nsafe links\nrender in one text view.",
            document.text,
        )
    }
}
