package com.example.videa.ai

import com.example.videa.style.VideaStyle
import com.example.videa.style.VideaStyleManager

/**
 * Propozycje są nieaktywne, dopóki użytkownik jawnie ich nie zatwierdzi.
 * Cofnięcie przywraca poprzednio aktywny styl.
 */
class VideaChangeApproval(private val styleManager: VideaStyleManager) {
    data class PendingChange(
        val proposal: VideaStyleProposal,
        val validation: VideaValidationResult,
        val createdAtEpochMillis: Long = System.currentTimeMillis(),
    )

    data class AppliedChange(
        val previousStyleId: String,
        val appliedStyleId: String,
        val appliedAtEpochMillis: Long = System.currentTimeMillis(),
    )

    private var pending: PendingChange? = null
    private var lastApplied: AppliedChange? = null

    @Synchronized
    fun stage(proposal: VideaStyleProposal): PendingChange {
        val checked = validate(proposal.style)
        return PendingChange(proposal, checked).also { pending = it }
    }

    @Synchronized
    fun getPending(): PendingChange? = pending

    @Synchronized
    fun reject(): Boolean {
        val hadPending = pending != null
        pending = null
        return hadPending
    }

    @Synchronized
    fun approve(): AppliedChange {
        val change = pending ?: error("Brak propozycji do zatwierdzenia.")
        require(change.validation.valid) { change.validation.errors.joinToString("\n") }
        // Walidacja powtórzona bezpośrednio przed zapisem.
        val latestValidation = validate(change.proposal.style)
        require(latestValidation.valid) { latestValidation.errors.joinToString("\n") }

        val previous = styleManager.getActiveStyle()
        val saved = styleManager.saveStyle(change.proposal.style.copy(source = "user"))
        check(styleManager.activateStyle(saved.id)) { "Nie udało się aktywować nowego stylu." }
        return AppliedChange(previous.id, saved.id).also {
            lastApplied = it
            pending = null
        }
    }

    @Synchronized
    fun undoLast(): Boolean {
        val applied = lastApplied ?: return false
        val restored = styleManager.activateStyle(applied.previousStyleId)
        if (restored) lastApplied = null
        return restored
    }

    private fun validate(style: VideaStyle): VideaValidationResult {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        if (style.name.isBlank()) errors += "Styl musi mieć nazwę."
        if (style.name.length > 80) errors += "Nazwa stylu jest za długa."
        if (style.cornerRadiusDp !in 0..40) errors += "Promień narożników jest poza zakresem."
        if (style.spacingDp !in 0..48) errors += "Odstęp jest poza zakresem."
        if (style.fontScale !in 0.8f..1.4f) errors += "Skala tekstu jest poza zakresem."
        if (style.background == style.text) warnings += "Kolor tekstu jest taki sam jak tło."
        return VideaValidationResult(errors.isEmpty(), errors, warnings)
    }
}