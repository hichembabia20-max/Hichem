package com.example

import com.example.data.model.ArabicCurriculum
import com.example.data.model.QuizMode
import com.example.data.model.VocabCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicCurriculumTest {

  @Test
  fun `alphabet contains all 28 unique letters`() {
    assertEquals(28, ArabicCurriculum.letters.size)
    assertEquals(28, ArabicCurriculum.letters.map { it.id }.distinct().size)
  }

  @Test
  fun `vocabulary covers all 8 categories`() {
    val categories = ArabicCurriculum.words.map { it.category }.toSet()
    assertEquals(VocabCategory.entries.toSet(), categories)
    assertTrue(ArabicCurriculum.words.size >= 40)
  }

  @Test
  fun `quiz generator produces valid 4-option questions for every mode`() {
    QuizMode.entries.forEach { mode ->
      val questions = ArabicCurriculum.generateQuizQuestions(mode, count = 5)
      assertEquals(5, questions.size)
      questions.forEach { q ->
        assertEquals(4, q.options.size)
        assertTrue(q.correctIndex in 0..3)
        assertTrue(q.audioText.isNotBlank())
      }
    }
  }
}
