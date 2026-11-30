package org.example.memosm.serialization

import com.google.gson.JsonParser
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import kotlin.time.Instant

internal class InstantTypeAdapter(
    private val readLegacySnapshots: Boolean = false,
) : TypeAdapter<Instant>() {
    override fun write(out: JsonWriter, value: Instant) {
        out.value(value.toString())
    }

    override fun read(reader: JsonReader): Instant? {
        if (readLegacySnapshots && reader.peek() == JsonToken.BEGIN_OBJECT) {
            val snapshot = JsonParser.parseReader(reader).asJsonObject
            val seconds = snapshot.get("epochSeconds") ?: return null
            val nanos = snapshot.get("nanosecondsOfSecond")
            return runCatching {
                Instant.fromEpochSeconds(seconds.asLong, nanos?.asLong ?: 0L)
            }.getOrNull()
        }
        val value = reader.nextString()
        return runCatching { Instant.parse(value) }.getOrNull()
    }
}
