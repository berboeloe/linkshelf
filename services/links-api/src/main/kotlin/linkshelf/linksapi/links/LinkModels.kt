package linkshelf.linksapi.links

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

/** Body of `POST /links`. Every field is optional here so a missing `url` becomes a clear 422 from [LinkService]. */
@Serializable
data class CreateLinkRequest(
    val url: String? = null,
    val title: String? = null,
    val note: String? = null,
    val tags: List<String>? = null,
)

/** A link as clients see it. The owner is never included. */
@Serializable
data class LinkResponse(
    val id: String,
    val url: String,
    val title: String?,
    val note: String?,
    val tags: List<String>,
    @SerialName("created_at") @Serializable(with = MillisInstantSerializer::class) val createdAt: Instant,
    @SerialName("updated_at") @Serializable(with = MillisInstantSerializer::class) val updatedAt: Instant,
)

/** A row of the `links` table. */
data class Link(
    val id: UUID,
    val ownerId: UUID,
    val url: String,
    val title: String?,
    val note: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    fun toResponse(tags: List<String> = emptyList()) =
        LinkResponse(id.toString(), url, title, note, tags, createdAt, updatedAt)
}

/** A link together with its tags, sorted. */
data class LinkWithTags(val link: Link, val tags: List<String>) {
    fun toResponse() = link.toResponse(tags)
}

/** Writes an [Instant] as RFC 3339 in UTC with exactly three fraction digits, e.g. `2026-12-13T05:01:02.345Z`. */
object MillisInstantSerializer : KSerializer<Instant> {
    private val format = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

    override val descriptor = PrimitiveSerialDescriptor("MillisInstant", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Instant) = encoder.encodeString(format.format(value))

    override fun deserialize(decoder: Decoder): Instant = Instant.parse(decoder.decodeString())
}
