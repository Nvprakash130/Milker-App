package com.example.domain.usecase

import com.example.data.repository.Session
import java.time.LocalDate

sealed class VoiceCommand {
    data class Add(val date: LocalDate, val session: Session, val litres: Float) : VoiceCommand()
    data class Edit(val date: LocalDate, val session: Session, val litres: Float) : VoiceCommand()
}

class ParseVoiceCommandUseCase {

    fun parse(input: String): VoiceCommand? {
        val text = input.lowercase().trim()
        val litres = extractLitres(text) ?: return null
        val session = extractSession(text)
        val date = extractDate(text)
        val isEdit = text.contains("edit") || 
                     text.contains("change") || 
                     text.contains("update") || 
                     text.contains("மாற்று") ||
                     text.contains("திருத்து") ||
                     text.contains("மாற்றுங்கள்")

        return if (isEdit)
            VoiceCommand.Edit(date, session, litres)
        else
            VoiceCommand.Add(date, session, litres)
    }

    private fun extractLitres(text: String): Float? {
        return when {
            text.contains("half") || text.contains("0.5") || text.contains("அரை") -> 0.5f
            text.contains("one and half") || text.contains("one and a half") || text.contains("1.5") || text.contains("ஒன்றரை") -> 1.5f
            text.contains("two and half") || text.contains("2.5") || text.contains("இரண்டரை") -> 2.5f
            text.contains("two") || text.contains("2") || text.contains("இரண்டு") -> 2.0f
            text.contains("three") || text.contains("3") || text.contains("மூன்று") -> 3.0f
            text.contains("four") || text.contains("4") || text.contains("நான்கு") -> 4.0f
            text.contains("five") || text.contains("5") || text.contains("ஐந்து") -> 5.0f
            text.contains("one") || text.contains("1") || text.contains("ஒரு") -> 1.0f
            else -> {
                // Try basic digit regex extraction
                val regex = "([0-9]+[\\.,][0-9]+|[0-9]+)".toRegex()
                val match = regex.find(text)
                match?.value?.toFloatOrNull()
            }
        }
    }

    private fun extractSession(text: String): Session {
        return if (text.contains("evening") || text.contains("night") || text.contains("மாலை") || text.contains("இரவு"))
            Session.EVENING 
        else 
            Session.MORNING
    }

    private fun extractDate(text: String): LocalDate {
        return when {
            text.contains("yesterday") || text.contains("நேற்று") -> 
                LocalDate.now().minusDays(1)
            text.contains("day before") || text.contains("முந்தா நாள்") -> 
                LocalDate.now().minusDays(2)
            else -> 
                LocalDate.now()
        }
    }
}
