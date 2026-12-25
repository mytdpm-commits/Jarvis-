package com.example.data.local

import kotlinx.coroutines.flow.Flow

class ChatRepository(private val chatDao: ChatDao) {

    fun observeConversations(query: String = ""): Flow<List<ConversationEntity>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            chatDao.observeConversations()
        } else {
            chatDao.searchConversations(trimmed)
        }
    }

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        chatDao.observeMessages(conversationId)

    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity> =
        chatDao.getMessagesOnce(conversationId)

    suspend fun createConversation(firstPrompt: String, languageCode: String): Long {
        val title = buildConversationTitle(firstPrompt)
        return chatDao.insertConversation(
            ConversationEntity(
                title = title,
                languageCode = languageCode,
                messageCount = 0,
                lastPreview = firstPrompt.take(80)
            )
        )
    }

    suspend fun appendMessage(
        conversationId: Long,
        role: String,
        content: String,
        languageTag: String = "auto",
        isError: Boolean = false
    ): Long {
        val id = chatDao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = role,
                content = content,
                languageTag = languageTag,
                isError = isError
            )
        )
        refreshSummary(conversationId, languageTag)
        return id
    }

    suspend fun updateMessage(id: Long, conversationId: Long, content: String, isError: Boolean = false, languageTag: String = "auto") {
        chatDao.updateMessageContent(id, content, isError)
        refreshSummary(conversationId, languageTag)
    }

    suspend fun deleteMessage(id: Long, conversationId: Long) {
        chatDao.deleteMessageById(id)
        refreshSummary(conversationId, "auto")
    }

    suspend fun renameConversation(id: Long, newTitle: String) {
        val clean = newTitle.trim().take(60)
        if (clean.isNotEmpty()) {
            chatDao.renameConversation(id, clean)
        }
    }

    suspend fun clearConversationMessages(conversationId: Long) {
        chatDao.deleteMessagesForConversation(conversationId)
        chatDao.updateConversationSummary(
            id = conversationId,
            count = 0,
            preview = "Cleared conversation",
            languageCode = "auto"
        )
    }

    suspend fun deleteConversation(id: Long) {
        chatDao.deleteConversationById(id)
    }

    suspend fun clearAllHistory() {
        chatDao.clearAllConversations()
    }

    private suspend fun refreshSummary(conversationId: Long, languageTag: String) {
        val msgs = chatDao.getMessagesOnce(conversationId)
        val lastText = msgs.lastOrNull()?.content?.replace('\n', ' ')?.trim().orEmpty().take(90)
        val existing = chatDao.getConversationById(conversationId)
        val resolvedLang = if (languageTag != "auto") languageTag else existing?.languageCode ?: "auto"
        chatDao.updateConversationSummary(
            id = conversationId,
            count = msgs.size,
            preview = lastText,
            languageCode = resolvedLang
        )
    }

    private fun buildConversationTitle(prompt: String): String {
        val clean = prompt.replace('\n', ' ').trim()
        return if (clean.isBlank()) {
            "New Session"
        } else if (clean.length <= 36) {
            clean
        } else {
            clean.take(36).substringBeforeLast(' ').ifBlank { clean.take(36) } + "…"
        }
    }
}
