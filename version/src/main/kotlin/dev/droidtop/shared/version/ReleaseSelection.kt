package dev.droidtop.shared.version

/** Selection rules for releases described by numbered tags and monotonic build codes. */
object ReleaseSelection {
    enum class Variant { STANDARD, ALTERNATE }

    data class DiscoveredRelease(val tag: String, val assetUrls: Map<String, String>)

    /**
     * Takes the first tag with the literal [prefix] and one or more digits as defined by the runtime's regex engine, in feed order.
     * Reads tags only through the first match. Reads all assets of that release in order, keeping
     * the last URL for each exact name. Errors reading a tag or a selected release's assets propagate.
     */
    fun <T> discoverNumberedBuild(
        releases: Iterable<T>,
        prefix: String,
        tagOf: (T) -> String,
        assetsOf: (T) -> Sequence<Pair<String, String>>,
    ): DiscoveredRelease? {
        val pattern = Regex(Regex.escape(prefix) + """\d+""")
        for (release in releases) {
            val tag = tagOf(release)
            if (pattern.matches(tag)) return DiscoveredRelease(tag, assetsOf(release).toMap(HashMap()))
        }
        return null
    }

    /**
     * Selects an alternate only when requested and advertised by a nonblank name. The selected
     * variant's metadata is the caller's to validate. Validation errors must not trigger fallback.
     */
    fun preferredVariant(preferAlternate: Boolean, alternateName: () -> String?): Variant =
        if (preferAlternate && !alternateName().isNullOrBlank()) Variant.ALTERNATE else Variant.STANDARD

    /** A published build is newer only when its build code is strictly greater. */
    fun isNewerBuild(installedCode: Long, publishedCode: Long): Boolean = publishedCode > installedCode
}
