// Thay thế org.json cho bản web, dựa trên kotlinx-serialization.
package org.json

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

private fun boc(v: Any): JsonElement = when (v) {
    is String -> JsonPrimitive(v)
    is Number -> JsonPrimitive(v)
    is JSONObject -> v.thanh()
    is JSONArray -> v.goc
    else -> error("Kiểu không hỗ trợ: $v")
}

class JSONObject private constructor(private val m: MutableMap<String, JsonElement>) {
    constructor() : this(LinkedHashMap())
    constructor(s: String) : this(Json.parseToJsonElement(s).jsonObject)
    internal constructor(o: JsonObject) : this(LinkedHashMap(o))

    fun has(k: String): Boolean = k in m
    fun put(k: String, v: Any): JSONObject = apply { m[k] = boc(v) }
    fun getString(k: String): String = m.getValue(k).jsonPrimitive.content
    fun getInt(k: String): Int = m.getValue(k).jsonPrimitive.int
    fun getLong(k: String): Long = m.getValue(k).jsonPrimitive.long
    fun getBoolean(k: String): Boolean = m.getValue(k).jsonPrimitive.boolean
    fun getJSONObject(k: String) = JSONObject(m.getValue(k).jsonObject)
    fun getJSONArray(k: String) = JSONArray(m.getValue(k).jsonArray)
    fun optString(k: String): String = m[k]?.jsonPrimitive?.contentOrNull ?: ""
    fun optJSONObject(k: String): JSONObject? = (m[k] as? JsonObject)?.let { JSONObject(it) }
    fun optJSONArray(k: String): JSONArray? = (m[k] as? JsonArray)?.let { JSONArray(it) }
    fun keys(): Iterator<String> = m.keys.iterator()
    internal fun thanh() = JsonObject(m)
    override fun toString() = thanh().toString()
}

class JSONArray internal constructor(internal val goc: JsonArray) {
    constructor(s: String) : this(Json.parseToJsonElement(s).jsonArray)
    constructor(ds: Collection<Any>) : this(JsonArray(ds.map(::boc)))

    fun length(): Int = goc.size
    fun getJSONObject(i: Int) = JSONObject(goc[i].jsonObject)
    fun getString(i: Int): String = goc[i].jsonPrimitive.content
    fun getInt(i: Int): Int = goc[i].jsonPrimitive.int
    override fun toString() = goc.toString()
}
