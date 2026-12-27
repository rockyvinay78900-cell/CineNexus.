package com.example.data.local

import android.content.Context
import com.example.data.model.AiChatMember
import com.example.data.model.AiChatMessage
import com.example.data.model.AiChatThread
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight on-device persistence for solo & group AI chat threads,
 * members, and emoji reactions using SharedPreferences + org.json.
 */
class AiChatThreadStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadThreads(): List<AiChatThread> {
        val raw = prefs.getString(KEY_THREADS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(parseThread(obj))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun loadActiveThreadId(): String? = prefs.getString(KEY_ACTIVE_ID, null)

    fun save(threads: List<AiChatThread>, activeThreadId: String) {
        val arr = JSONArray()
        threads.take(MAX_THREADS).forEach { thread ->
            arr.put(serializeThread(thread))
        }
        prefs.edit()
            .putString(KEY_THREADS, arr.toString())
            .putString(KEY_ACTIVE_ID, activeThreadId)
            .apply()
    }

    private fun serializeThread(thread: AiChatThread): JSONObject {
        val membersArr = JSONArray()
        thread.members.forEach { m ->
            membersArr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("name", m.name)
                    .put("colorHex", m.colorHex)
                    .put("photoUrl", m.photoUrl ?: JSONObject.NULL)
            )
        }
        val messagesArr = JSONArray()
        thread.messages.takeLast(MAX_MESSAGES_PER_THREAD).forEach { msg ->
            val movieIdsArr = JSONArray()
            msg.recommendedMovieIds.forEach { movieIdsArr.put(it) }
            val reactObj = JSONObject()
            msg.reactions.forEach { (emoji, count) -> reactObj.put(emoji, count) }
            val myReactArr = JSONArray()
            msg.myReactions.forEach { myReactArr.put(it) }
            messagesArr.put(
                JSONObject()
                    .put("id", msg.id)
                    .put("isUser", msg.isUser)
                    .put("text", msg.text)
                    .put("recommendedMovieIds", movieIdsArr)
                    .put("timestampMillis", msg.timestampMillis)
                    .put("senderName", msg.senderName ?: JSONObject.NULL)
                    .put("senderColorHex", msg.senderColorHex ?: JSONObject.NULL)
                    .put("reactions", reactObj)
                    .put("myReactions", myReactArr)
            )
        }
        return JSONObject()
            .put("id", thread.id)
            .put("title", thread.title)
            .put("isGroup", thread.isGroup)
            .put("updatedAtMillis", thread.updatedAtMillis)
            .put("members", membersArr)
            .put("messages", messagesArr)
    }

    private fun parseThread(obj: JSONObject): AiChatThread {
        val members = buildList {
            val arr = obj.optJSONArray("members") ?: return@buildList
            for (i in 0 until arr.length()) {
                val m = arr.getJSONObject(i)
                add(
                    AiChatMember(
                        id = m.optString("id"),
                        name = m.optString("name"),
                        colorHex = m.optLong("colorHex", 0xFFE11D48L),
                        photoUrl = m.optString("photoUrl").takeIf { it.isNotBlank() && it != "null" }
                    )
                )
            }
        }
        val messages = buildList {
            val arr = obj.optJSONArray("messages") ?: return@buildList
            for (i in 0 until arr.length()) {
                val msg = arr.getJSONObject(i)
                val movieIds = buildList {
                    val mArr = msg.optJSONArray("recommendedMovieIds") ?: return@buildList
                    for (j in 0 until mArr.length()) add(mArr.optString(j))
                }
                val reactions = buildMap {
                    val rObj = msg.optJSONObject("reactions") ?: return@buildMap
                    val keys = rObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = rObj.optInt(k, 0)
                        if (v > 0) put(k, v)
                    }
                }
                val myReactions = buildSet {
                    val mrArr = msg.optJSONArray("myReactions") ?: return@buildSet
                    for (j in 0 until mrArr.length()) add(mrArr.optString(j))
                }
                add(
                    AiChatMessage(
                        id = msg.optString("id"),
                        isUser = msg.optBoolean("isUser", false),
                        text = msg.optString("text"),
                        recommendedMovieIds = movieIds,
                        timestampMillis = msg.optLong("timestampMillis", System.currentTimeMillis()),
                        senderName = msg.optString("senderName").takeIf { it.isNotBlank() && it != "null" },
                        senderColorHex = if (msg.has("senderColorHex") && !msg.isNull("senderColorHex")) msg.optLong("senderColorHex") else null,
                        reactions = reactions,
                        myReactions = myReactions
                    )
                )
            }
        }
        return AiChatThread(
            id = obj.optString("id"),
            title = obj.optString("title", "New Movie Chat"),
            isGroup = obj.optBoolean("isGroup", false),
            members = members,
            messages = messages,
            updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
        )
    }

    companion object {
        private const val PREFS_NAME = "cinenexus_ai_threads_v1"
        private const val KEY_THREADS = "threads_json"
        private const val KEY_ACTIVE_ID = "active_thread_id"
        private const val MAX_THREADS = 25
        private const val MAX_MESSAGES_PER_THREAD = 60
    }
}
