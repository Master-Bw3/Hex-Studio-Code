package hexxyApi

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.Url
import io.ktor.http.isSuccess
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlin.String
import kotlin.collections.List
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy

class BookOfHexxyApi(urlString: String) {
    val url = Url(urlString)

    @OptIn(ExperimentalSerializationApi::class)
    private val client = HttpClient(Js) {
        install(ContentNegotiation) {
            json(Json {
                namingStrategy = JsonNamingStrategy.SnakeCase
            })
        }
    }

    suspend fun getData(version: String): HexxyRegistry? {
        val response = client.get("$url/v/$version/registry.json")

        return if (response.status.isSuccess()) {
            val data: HexxyApiRegistryResponse = response.body()
            HexxyRegistry(data)
        } else null
    }
}

class HexDebugApi(urlString: String) {
    val url = Url(urlString)

    @OptIn(ExperimentalSerializationApi::class)
    private val client = HttpClient(Js) {
        install(ContentNegotiation) {
            json(Json {
                namingStrategy = JsonNamingStrategy.SnakeCase
            })
        }
    }

    suspend fun getVersion(): String? {
        val response = client.get("$url/api/version")

        return if (response.status.isSuccess()) {
            val data: HexDebugApiVersionResponse = response.body()

            data.version
        } else null
    }
}


class HexxyRegistry internal constructor(response: HexxyApiRegistryResponse) {
    val mods: Map<String, ModEntry> = response.mods
    val specialHandlers: Map<Identifier, SpecialHandler> = response.specialHandlers
    val pregeneratedNumbers: Map<Int, Pattern> = response.pregeneratedNumbers
    val categories: Map<Identifier, Category> = response.categories
    val entries: Map<Identifier, Entry> = response.entries
    val pages: Map<Identifier, Page> = response.pages
    val recipes: Map<Identifier, List<Recipe>> = response.recipes
    val actions: Map<Identifier, Action> = response.patterns

    private val actionIdByName: Map<String, Identifier> =
        actions.entries.associate { entry -> entry.value.name.lowercase().replace(" ", "") to entry.key }


    fun getActionByName(name: String): Action? {
        val normalizedName = name.lowercase().replace(" ", "")
        val id = actionIdByName[normalizedName] ?: return null
        return actions[id]
    }

    private val actionIdBySignature: Map<String, Identifier> =
        actions.entries.associate { entry -> entry.value.signature to entry.key }


    fun getActionBySignature(signature: String): Action? {
        val id = actionIdBySignature[signature] ?: return null
        return actions[id]
    }
}


@Serializable
internal data class HexxyApiRegistryResponse(
    val mods: Map<String, ModEntry>,
    val patterns: Map<Identifier, Action>,
    val specialHandlers: Map<Identifier, SpecialHandler>,
    val pregeneratedNumbers: Map<Int, Pattern>,
    val categories: Map<Identifier, Category>,
    val entries: Map<Identifier, Entry>,
    val pages: Map<Identifier, Page>,
    val recipes: Map<Identifier, List<Recipe>>
)

@Serializable
data class ModEntry(
    val version: String,
    val bookUrl: String,
    val bookTitle: String,
    val bookDescription: String,
    val source: BookSource,
    val patternCount: Int,
    val documentedPatternCount: Int,
    val specialHandlerCount: Int,
    val firstPartyOperatorCount: Int,
    val thirdPartyOperatorCount: Int,
    val categoryCount: Int,
    val entryCount: Int,
    val linkablePageCount: Int,
    val recipeCount: Int,
    val id: String,
    val name: String,
    val description: String,
    val iconUrl: String?,
    val curseforgeSlug: String?,
    val modrinthSlug: String?,
    val modloaders: List<String>
)

@Serializable
data class BookSource(
    val author: String,
    val repo: String,
    val commit: String,
    val type: String
)

@Serializable
data class Action(
    val id: Identifier,
    val name: String,
    val direction: String,
    val signature: String,
    val isPerWorld: Boolean,
    val displayOnly: Boolean,
    val displayAs: String?,
    val operators: List<Operator>
)

@Serializable
data class Operator(
    val description: String,
    val inputs: String?,
    val outputs: String?,
    val bookUrl: String,
    val modId: String
)

@Serializable
data class SpecialHandler(
    val id: Identifier,
    val rawName: String,
    val baseName: String,
    val operator: Operator
)

@Serializable
data class Pattern(
    val direction: String,
    val signature: String
)

@Serializable
data class Category(
    val modId: String,
    val url: String,
    val iconUrls: List<String>,
    val id: Identifier,
    val name: String,
    val description: String
)

@Serializable
data class Entry(
    val modId: String,
    val url: String,
    val iconUrls: List<String>,
    val categoryId: Identifier,
    val id: Identifier,
    val name: String,
    val color: Color?
)

@Serializable
data class Color(
    val value: String
)

@Serializable
data class Page(
    val modId: String,
    val url: String,
    val iconUrls: List<String>,
    val entryId: Identifier,
    val anchor: String,
    val title: String,
    val text: String?
)

@Serializable(with = IdentifierSerializer::class)
data class Identifier(
    val namespace: String,
    val path: String
) {
    override fun toString() = "${namespace}:${path}"
}

@Serializable
data class Recipe(
    val modId: String,
    val iconUrls: List<String>,
    val entryId: Identifier,
    val pageKey: String?,
    val type: Identifier,
    val id: Identifier,
    val name: String,
    val description: String?
)

object IdentifierSerializer : KSerializer<Identifier> {
    override val descriptor = PrimitiveSerialDescriptor(
        "Minecraft.hexxyApi.Identifier",
        PrimitiveKind.STRING
    )

    override fun serialize(
        encoder: Encoder,
        value: Identifier
    ) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(
        decoder: Decoder
    ): Identifier {
        val value = decoder.decodeString()

        val (namespace, path) = value.split(':', limit = 2).let {
            require(it.size == 2) {
                "Invalid identifier: $value"
            }
            it[0] to it[1]
        }

        return Identifier(
            namespace = namespace,
            path = path
        )
    }
}


@Serializable
internal data class HexDebugApiVersionResponse(
    val version: String,
    val environment: String,
    val deployment: Deployment
)

@Serializable
internal data class Deployment(
    val timestamp: String,
    val commitSha: String
)


