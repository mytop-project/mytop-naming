package dev.droidtop.shared.version

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseSelectionTest {
    private val prefix = "v1.2-dev."

    @Test
    fun usesFeedOrderAndReadsAssetsOfOnlyTheFirstMatch() {
        val feed = listOf("stable", "v1x2-devx9", "v1.2-dev.007", "v1.2-dev.999", null)
        val reads = mutableListOf<String>()

        val selected = ReleaseSelection.discoverNumberedBuild(
            feed,
            prefix,
            tagOf = { requireNotNull(it).also(reads::add) },
            assetsOf = { tag ->
                reads += "assets:$tag"
                sequenceOf("release-info.json" to "metadata")
            },
        )

        assertEquals("v1.2-dev.007", selected?.tag)
        assertEquals(mapOf("release-info.json" to "metadata"), selected?.assetUrls)
        assertEquals(feed.take(3) + "assets:v1.2-dev.007", reads)
    }

    @Test
    fun requiresAnEntireTagWithAtLeastOneDigit() {
        val feed = listOf("testing", "v1.2-dev.", "v1.2-dev.9-extra", "v1.2-dev.9\n")
        assertNull(ReleaseSelection.discoverNumberedBuild(feed, prefix, { it }) { error("Assets were read") })
        val longTag = prefix + "9".repeat(128)
        assertEquals(longTag, ReleaseSelection.discoverNumberedBuild(listOf(longTag), prefix, { it }) { emptySequence() }?.tag)
    }

    @Test
    fun preservesTheOriginalRegexDigitBehaviorOnTheCurrentRuntime() {
        val original = Regex("""^v1\.2-dev\.\d+$""")
        for (tag in listOf("v1.2-dev.7", "v1.2-dev.٧", "v1.2-dev.７", "v1.2-dev.Ⅶ")) {
            val result = ReleaseSelection.discoverNumberedBuild(listOf(tag), prefix, { it }) { emptySequence() }
            assertEquals(original.matches(tag), result != null)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun propagatesUnreadableTagsBeforeAMatch() {
        ReleaseSelection.discoverNumberedBuild(listOf(null, "v1.2-dev.9"), prefix, { requireNotNull(it) }) {
            error("Assets were read")
        }
    }

    @Test
    fun indexesAllAssetsByExactNameWithLastDuplicateWinning() {
        val selected = requireNotNull(ReleaseSelection.discoverNumberedBuild(listOf("v1.2-dev.9"), prefix, { it }) {
            sequenceOf("app.apk" to "old", "App.apk" to "case", "app.apk" to "new", "blank" to "")
        })

        assertEquals("new", selected.assetUrls["app.apk"])
        assertEquals("case", selected.assetUrls["App.apk"])
        assertEquals("", selected.assetUrls["blank"])
        assertNull(selected.assetUrls["APP.apk"])
    }

    @Test(expected = IllegalStateException::class)
    fun propagatesUnreadableAssetsEvenAfterFindingMetadata() {
        ReleaseSelection.discoverNumberedBuild(listOf("v1.2-dev.9"), prefix, { it }) {
            sequence {
                yield("release-info.json" to "metadata")
                error("Unreadable asset")
            }
        }
    }

    @Test
    fun fallsBackOnlyWhenTheAlternateIsUnrequestedOrUnadvertised() {
        val standard = ReleaseSelection.Variant.STANDARD
        val alternate = ReleaseSelection.Variant.ALTERNATE
        assertEquals(standard, ReleaseSelection.preferredVariant(false) { error("Metadata was read") })
        assertEquals(standard, ReleaseSelection.preferredVariant(true) { null })
        assertEquals(standard, ReleaseSelection.preferredVariant(true) { "" })
        assertEquals(standard, ReleaseSelection.preferredVariant(true) { " \t" })
        assertEquals(alternate, ReleaseSelection.preferredVariant(true) { "alternate.apk" })
    }

    @Test
    fun comparesFullWidthBuildCodesStrictly() {
        assertFalse(ReleaseSelection.isNewerBuild(42, 42))
        assertFalse(ReleaseSelection.isNewerBuild(42, 41))
        assertTrue(ReleaseSelection.isNewerBuild(42, 43))
        assertTrue(ReleaseSelection.isNewerBuild(Long.MAX_VALUE - 1, Long.MAX_VALUE))
        assertFalse(ReleaseSelection.isNewerBuild(Long.MAX_VALUE, Long.MIN_VALUE))
        assertTrue(ReleaseSelection.isNewerBuild(Long.MIN_VALUE, Long.MAX_VALUE))
    }
}
