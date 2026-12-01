package org.example.memosm.data

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import org.example.memosm.model.Account

internal class StoredAccounts(private val gson: Gson) {
    fun decode(json: String?): List<Account> {
        if (json.isNullOrEmpty()) return emptyList()

        val rows = try {
            JsonParser.parseString(json).takeIf { it.isJsonArray }?.asJsonArray
        } catch (_: JsonParseException) {
            null
        } ?: return emptyList()

        return rows.mapNotNull { row ->
            if (!row.isJsonObject) return@mapNotNull null
            try {
                decodeAccount(row.asJsonObject)
            } catch (_: JsonParseException) {
                null
            }
        }
    }

    private fun decodeAccount(row: JsonObject): Account? {
        if (row.has("hostUrl") || !row.has("a") || !row.has("b") || !row.has("i")) {
            return gson.fromJson(row, Account::class.java)
        }

        // The v0.0.15.i and matching Canary mappings are identical for these records.
        val restored = row.restoreFieldNames(releaseAccountFields)
        val user = restored.get("user")
        if (user?.isJsonObject == true) {
            restored.add("user", user.asJsonObject.restoreFieldNames(releaseUserFields))
        }

        val account = gson.fromJson(restored, Account::class.java)
        // The affected build could rewrite old accounts after reading their credentials as empty.
        return account.takeUnless { it.hostUrl.isNullOrBlank() || it.accessToken.isNullOrBlank() || it.id.isNullOrBlank() }
    }

    private fun JsonObject.restoreFieldNames(fields: List<String>): JsonObject = JsonObject().also { restored ->
        fields.forEachIndexed { index, name ->
            get(('a' + index).toString())?.let { restored.add(name, it) }
        }
    }

    private companion object {
        val releaseAccountFields = listOf(
            "hostUrl", "accessToken", "name", "displayName", "avatarUrl", "email",
            "description", "isActive", "id", "lastUsed", "user",
        )
        val releaseUserFields = listOf(
            "name", "role", "username", "email", "displayName", "avatarUrl",
            "description", "password", "state", "createTime", "updateTime", "token",
        )
    }
}
