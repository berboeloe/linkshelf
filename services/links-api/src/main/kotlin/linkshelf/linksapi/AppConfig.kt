package linkshelf.linksapi

/** Settings read from environment variables at startup. Local defaults let `./gradlew run` work without a `.env`. */
data class AppConfig(
    val port: Int,
    val dbUrl: String,
    val dbUser: String,
    val dbPassword: String,
) {
    companion object {
        fun fromEnv(env: Map<String, String> = System.getenv()): AppConfig {
            val rawPort = env["PORT"] ?: "8080"
            val port = requireNotNull(rawPort.toIntOrNull()?.takeIf { it in 1..65535 }) {
                "PORT must be a number from 1 to 65535, got '$rawPort'"
            }
            return AppConfig(
                port = port,
                dbUrl = env["DB_URL"] ?: "jdbc:postgresql://localhost:5432/linkshelf",
                dbUser = env["DB_USER"] ?: "linkshelf",
                dbPassword = env["DB_PASSWORD"] ?: "",
            )
        }
    }
}
