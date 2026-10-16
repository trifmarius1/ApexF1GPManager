package com.apex.gpm26.career

import com.apex.gpm26.model.CareerState
import kotlinx.serialization.json.Json

object SaveCodec {
    val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    fun encode(state: CareerState): String = json.encodeToString(CareerState.serializer(), state)

    fun decode(raw: String): CareerState {
        require(raw.length < 2_000_000) { "Save file too large" }
        return json.decodeFromString(CareerState.serializer(), raw)
    }

    fun roundTrip(state: CareerState): CareerState = decode(encode(state))
}
