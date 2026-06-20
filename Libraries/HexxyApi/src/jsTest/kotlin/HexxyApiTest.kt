import com.goncalossilva.resources.Resource
import hexxyApi.HexxyApiResponse
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlin.test.Test

class HexxyApiTest {

    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json { namingStrategy = JsonNamingStrategy.SnakeCase }

    @Test
    fun testDeserialize() {
        val responseDataString = Resource("api-data.json").readText()
        
        val deserialized: HexxyApiResponse = json
            .decodeFromString(responseDataString)
    }
}