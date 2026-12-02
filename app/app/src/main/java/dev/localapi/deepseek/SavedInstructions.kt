package dev.localapi.deepseek

import java.util.UUID

data class SavedInstruction(
    val id: String,
    val name: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class InstructionValidationError(val message: String) {
    EMPTY_NAME("Введите название инструкции"),
    NAME_TOO_LONG("Название не длиннее 80 символов"),
    DUPLICATE_NAME("Инструкция с таким названием уже существует"),
    EMPTY_CONTENT("Введите текст инструкции")
}

sealed class SaveInstructionOutcome {
    data class Saved(val instruction: SavedInstruction, val updated: Boolean) : SaveInstructionOutcome()
    data class Error(val error: InstructionValidationError) : SaveInstructionOutcome()
}

object SavedInstructionStore {
    const val MAX_NAME_LENGTH = 80

    data class UpsertResult(
        val items: List<SavedInstruction>,
        val saved: SavedInstruction,
        val updated: Boolean
    )

    fun hasNameConflict(
        existing: List<SavedInstruction>,
        name: String,
        ignoreId: String? = null
    ): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) return false
        return existing.any { it.id != ignoreId && it.name.trim().equals(clean, ignoreCase = true) }
    }

    fun validateName(
        existing: List<SavedInstruction>,
        name: String,
        editId: String? = null
    ): InstructionValidationError? {
        val clean = name.trim()
        if (clean.isEmpty()) return InstructionValidationError.EMPTY_NAME
        if (clean.length > MAX_NAME_LENGTH) return InstructionValidationError.NAME_TOO_LONG
        if (hasNameConflict(existing, clean, ignoreId = editId)) {
            return InstructionValidationError.DUPLICATE_NAME
        }
        return null
    }

    fun validateContent(content: String): InstructionValidationError? {
        return if (content.trim().isEmpty()) InstructionValidationError.EMPTY_CONTENT else null
    }

    fun validate(
        existing: List<SavedInstruction>,
        name: String,
        content: String,
        editId: String? = null
    ): InstructionValidationError? = validateName(existing, name, editId) ?: validateContent(content)

    fun upsert(
        existing: List<SavedInstruction>,
        name: String,
        content: String,
        editId: String? = null,
        now: Long = System.currentTimeMillis(),
        idGen: () -> String = { UUID.randomUUID().toString() }
    ): UpsertResult {
        val err = validate(existing, name, content, editId)
        require(err == null) { err?.message ?: "Некорректная инструкция" }

        val cleanName = name.trim()
        val cleanContent = content.trim()
        if (editId != null) {
            val idx = existing.indexOfFirst { it.id == editId }
            if (idx >= 0) {
                val updatedItem = existing[idx].copy(
                    name = cleanName,
                    content = cleanContent,
                    updatedAt = now
                )
                val out = existing.toMutableList()
                out[idx] = updatedItem
                return UpsertResult(out, updatedItem, updated = true)
            }
        }
        val created = SavedInstruction(
            id = idGen(),
            name = cleanName,
            content = cleanContent,
            updatedAt = now
        )
        return UpsertResult(listOf(created) + existing, created, updated = false)
    }

    fun delete(existing: List<SavedInstruction>, id: String): List<SavedInstruction> =
        existing.filterNot { it.id == id }

    fun resolveActiveId(
        items: List<SavedInstruction>,
        storedActiveId: String?,
        currentPrompt: String
    ): String? {
        val cleanPrompt = currentPrompt.trim()
        if (cleanPrompt.isEmpty() || storedActiveId.isNullOrBlank()) return null
        val match = items.firstOrNull { it.id == storedActiveId } ?: return null
        return if (match.content == cleanPrompt) match.id else null
    }

    fun encodeJson(items: List<SavedInstruction>): String {
        val sb = StringBuilder(items.size * 96 + 2)
        sb.append('[')
        items.forEachIndexed { index, item ->
            if (index > 0) sb.append(',')
            sb.append("{\"id\":")
            appendJsonString(sb, item.id)
            sb.append(",\"name\":")
            appendJsonString(sb, item.name)
            sb.append(",\"content\":")
            appendJsonString(sb, item.content)
            sb.append(",\"updatedAt\":")
            sb.append(item.updatedAt)
            sb.append('}')
        }
        sb.append(']')
        return sb.toString()
    }

    fun decodeJson(raw: String?): List<SavedInstruction> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val parser = JsonReader(raw)
            val parsed = parser.parseRootArray() ?: return emptyList()
            val seen = HashSet<String>(parsed.size)
            val out = ArrayList<SavedInstruction>(parsed.size)
            for (obj in parsed) {
                val id = (obj["id"] as? String)?.trim().orEmpty()
                val name = (obj["name"] as? String)?.trim().orEmpty()
                val content = (obj["content"] as? String)?.trim().orEmpty()
                val updatedAt = (obj["updatedAt"] as? Number)?.toLong() ?: 0L
                if (id.isNotEmpty() && name.isNotEmpty() && content.isNotEmpty() && seen.add(id)) {
                    out.add(SavedInstruction(id = id, name = name, content = content, updatedAt = updatedAt))
                }
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun appendJsonString(sb: StringBuilder, value: String) {
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append("\\u")
                    sb.append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
    }

    private class JsonReader(private val src: String) {
        private var pos = 0

        fun parseRootArray(): List<Map<String, Any?>>? {
            skipWhitespace()
            if (peek() != '[') return null
            pos++
            val list = ArrayList<Map<String, Any?>>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return list
            }
            while (pos < src.length) {
                skipWhitespace()
                val elem = parseValue()
                if (elem is Map<*, *>) {
                    @Suppress("UNCHECKED_CAST")
                    list.add(elem as Map<String, Any?>)
                }
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> return null
                }
            }
            return null
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            return when (val ch = peek()) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> consumeLiteral("true", true)
                'f' -> consumeLiteral("false", false)
                'n' -> consumeLiteral("null", null)
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected char $ch at $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            val map = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (peek() == '}') {
                pos++
                return map
            }
            while (pos < src.length) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Expected , or } at $pos")
                }
            }
            throw IllegalArgumentException("Unterminated object")
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            val list = ArrayList<Any?>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return list
            }
            while (pos < src.length) {
                list.add(parseValue())
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Expected , or ] at $pos")
                }
            }
            throw IllegalArgumentException("Unterminated array")
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) throw IllegalArgumentException("Unterminated escape")
                        when (val esc = src[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > src.length) throw IllegalArgumentException("Bad unicode escape")
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> throw IllegalArgumentException("Invalid escape \\$esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            throw IllegalArgumentException("Unterminated string")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
            var isFloat = false
            if (peek() == '.') {
                isFloat = true
                pos++
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            if (peek() == 'e' || peek() == 'E') {
                isFloat = true
                pos++
                if (peek() == '+' || peek() == '-') pos++
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            val token = src.substring(start, pos)
            return if (isFloat) token.toDouble() else token.toLong()
        }

        private fun consumeLiteral(lit: String, result: Any?): Any? {
            if (!src.startsWith(lit, pos)) throw IllegalArgumentException("Expected $lit at $pos")
            pos += lit.length
            return result
        }

        private fun expect(ch: Char) {
            if (peek() != ch) throw IllegalArgumentException("Expected $ch at $pos")
            pos++
        }

        private fun peek(): Char? = if (pos < src.length) src[pos] else null

        private fun skipWhitespace() {
            while (pos < src.length && src[pos] in " \t\r\n") pos++
        }
    }
}
