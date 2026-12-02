package dev.localapi.deepseek

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedInstructionStoreTest {

    @Test
    fun requiresNameAndContentWhenValidating() {
        assertEquals(
            InstructionValidationError.EMPTY_NAME,
            SavedInstructionStore.validate(emptyList(), "   ", "Отвечай кратко")
        )
        assertEquals(
            InstructionValidationError.EMPTY_CONTENT,
            SavedInstructionStore.validate(emptyList(), "Краткость", "   ")
        )
        assertEquals(
            InstructionValidationError.NAME_TOO_LONG,
            SavedInstructionStore.validate(emptyList(), "А".repeat(81), "Текст")
        )
        assertNull(
            SavedInstructionStore.validate(emptyList(), "Код-ревью", "Указывай баги и риски")
        )
    }

    @Test
    fun preventsDuplicateNamesCaseInsensitiveExceptWhenEditingSameItem() {
        val existing = listOf(
            SavedInstruction("id-1", "Код-ревью", "Проверяй код", 100L),
            SavedInstruction("id-2", "Переводчик", "Переводи на русский", 200L)
        )
        assertEquals(
            InstructionValidationError.DUPLICATE_NAME,
            SavedInstructionStore.validate(existing, "  код-ревью  ", "Другой текст")
        )
        assertEquals(
            InstructionValidationError.DUPLICATE_NAME,
            SavedInstructionStore.validate(existing, "переводчик", "Текст", editId = "id-1")
        )
        assertNull(
            SavedInstructionStore.validate(existing, "Код-ревью", "Обновлённый текст", editId = "id-1")
        )
    }

    @Test
    fun upsertCreatesPrependedItemAndUpdatesInPlace() {
        val created = SavedInstructionStore.upsert(
            existing = emptyList(),
            name = "  Кратко  ",
            content = "  Отвечай в 3 предложениях  ",
            now = 1000L,
            idGen = { "p1" }
        )
        assertFalse(created.updated)
        assertEquals(SavedInstruction("p1", "Кратко", "Отвечай в 3 предложениях", 1000L), created.saved)

        val second = SavedInstructionStore.upsert(
            existing = created.items,
            name = "Архитектор",
            content = "Проектируй модульно",
            now = 2000L,
            idGen = { "p2" }
        )
        assertEquals(listOf("p2", "p1"), second.items.map { it.id })

        val edited = SavedInstructionStore.upsert(
            existing = second.items,
            name = "Кратко и ясно",
            content = "Не больше 2 абзацев",
            editId = "p1",
            now = 3000L
        )
        assertTrue(edited.updated)
        assertEquals(listOf("p2", "p1"), edited.items.map { it.id })
        assertEquals("Кратко и ясно", edited.items[1].name)
        assertEquals("Не больше 2 абзацев", edited.items[1].content)
        assertEquals(3000L, edited.items[1].updatedAt)
    }

    @Test
    fun deletesByIdAndResolvesActiveInstruction() {
        val items = listOf(
            SavedInstruction("a", "Редактор", "Исправляй стиль", 10L),
            SavedInstruction("b", "Учитель", "Объясняй по шагам", 20L)
        )
        assertEquals("a", SavedInstructionStore.resolveActiveId(items, "a", "Исправляй стиль"))
        assertNull(SavedInstructionStore.resolveActiveId(items, "a", "Другой текст"))
        assertNull(SavedInstructionStore.resolveActiveId(items, "missing", "Исправляй стиль"))
        assertNull(SavedInstructionStore.resolveActiveId(items, "a", ""))

        val afterDelete = SavedInstructionStore.delete(items, "a")
        assertEquals(listOf("b"), afterDelete.map { it.id })
        assertNull(SavedInstructionStore.resolveActiveId(afterDelete, "a", "Исправляй стиль"))
    }

    @Test
    fun jsonRoundTripPreservesUnicodeQuotesNewlinesAndBackslashes() {
        val tricky = listOf(
            SavedInstruction(
                id = "u-1",
                name = "JSON & \"Код\" \\ Тест 🚀",
                content = "Строка 1\nСтрока 2\tс табом\r\n{\"key\": \"val\", \"path\": \"C:\\\\tmp\\\\a\"}",
                updatedAt = 1730000000123L
            ),
            SavedInstruction(
                id = "u-2",
                name = "Простой",
                content = "Обычная инструкция",
                updatedAt = 1730000000999L
            )
        )
        val encoded = SavedInstructionStore.encodeJson(tricky)
        assertTrue(encoded.startsWith("[") && encoded.endsWith("]"))
        val decoded = SavedInstructionStore.decodeJson(encoded)
        assertEquals(tricky, decoded)
    }

    @Test
    fun decodeJsonHandlesCorruptAndMalformedInputSafely() {
        assertEquals(emptyList<SavedInstruction>(), SavedInstructionStore.decodeJson(null))
        assertEquals(emptyList<SavedInstruction>(), SavedInstructionStore.decodeJson(""))
        assertEquals(emptyList<SavedInstruction>(), SavedInstructionStore.decodeJson("not json"))
        assertEquals(emptyList<SavedInstruction>(), SavedInstructionStore.decodeJson("{\"wrong\":true}"))

        val partial = """[{"id":"1","name":"OK","content":"Text","updatedAt":42,"extra":{"nested":[1,true,null]}},{"id":"2","name":"   ","content":"NoName"},{"id":"1","name":"Dup","content":"Dup"}]"""
        val parsed = SavedInstructionStore.decodeJson(partial)
        assertEquals(1, parsed.size)
        assertNotNull(parsed.firstOrNull())
        assertEquals("1", parsed[0].id)
        assertEquals("OK", parsed[0].name)
        assertEquals("Text", parsed[0].content)
        assertEquals(42L, parsed[0].updatedAt)
    }
}
