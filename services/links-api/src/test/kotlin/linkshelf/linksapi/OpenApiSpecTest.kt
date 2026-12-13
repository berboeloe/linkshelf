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
}
