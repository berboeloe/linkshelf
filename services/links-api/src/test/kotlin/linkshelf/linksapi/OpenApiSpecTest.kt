package linkshelf.linksapi

import io.swagger.v3.parser.OpenAPIV3Parser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class OpenApiSpecTest {
    @Test
    fun `openapi yaml parses and documents health and the Error schema`() {
        val yaml = javaClass.getResource("/openapi.yaml")?.readText()
        assertNotNull(yaml, "openapi.yaml is on the classpath")

        val result = OpenAPIV3Parser().readContents(yaml, null, null)

        assertTrue(result.messages.isNullOrEmpty(), "no parse problems: ${result.messages}")
        val api = assertNotNull(result.openAPI)
        assertNotNull(api.paths["/health"]?.get, "GET /health documented")
        val codes = api.components.schemas["Error"]?.properties?.get("error")?.properties?.get("code")?.enum
        assertEquals(
            setOf(
                "invalid_json", "link_not_found", "tag_not_found", "route_not_found", "method_not_allowed",
                "duplicate_url", "payload_too_large", "unsupported_media_type", "validation_failed",
                "invalid_cursor", "internal_error", "database_unavailable",
            ),
            codes?.map { it.toString() }?.toSet(),
        )
    }

    @Test
    fun `openapi yaml documents POST links with the Link schema`() {
        val api = assertNotNull(OpenAPIV3Parser().readContents(javaClass.getResource("/openapi.yaml")!!.readText(), null, null).openAPI)
        val post = assertNotNull(api.paths["/links"]?.post, "POST /links documented")
        assertEquals(setOf("201", "400", "409", "413", "415", "422"), post.responses.keys.toSet())
        val conflict = assertNotNull(post.responses["409"]?.content?.get("application/json")?.schema?.`$ref`)
        assertEquals("#/components/schemas/DuplicateUrlError", conflict)
        val details = api.components.schemas["DuplicateUrlError"]?.properties?.get("error")?.properties?.get("details")
        assertEquals(listOf("existing_id"), details?.required)
        val schemas = api.components.schemas
        assertEquals<Set<String>?>(setOf("url", "title", "note", "tags"), schemas["CreateLinkRequest"]?.properties?.keys)
        val tags = assertNotNull(schemas["CreateLinkRequest"]?.properties?.get("tags"))
        assertEquals(null, tags.maxItems, "duplicates are merged, so the raw list has no item limit")
        assertEquals("^[a-z0-9_-]{1,50}$", tags.items?.pattern)
        assertEquals<Set<String>?>(
            setOf("id", "url", "title", "note", "tags", "created_at", "updated_at"),
            schemas["Link"]?.properties?.keys,
        )
        assertEquals<Set<String>?>(schemas["Link"]?.properties?.keys, schemas["Link"]?.required?.toSet())
    }
}
