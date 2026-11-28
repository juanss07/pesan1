package com.example

import com.example.ui.GridCell
import com.example.ui.UniverseStep
import com.example.ui.UniverseViewModel
import com.example.util.WhatsAppLauncher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UniverseViewModelTest {

    @Test
    fun `word search finds STAR CUTE MINE and unlocks continue`() {
        val vm = UniverseViewModel()
        assertFalse(vm.uiState.value.wordSearch.allWordsFound)

        // ROSE -> row 0, cols 0..3
        vm.commitWordSelection(listOf(GridCell(0, 0), GridCell(0, 1), GridCell(0, 2), GridCell(0, 3)))
        assertEquals(setOf("ROSE"), vm.uiState.value.wordSearch.foundWords)
        assertEquals("ROSE", vm.uiState.value.wordSearch.lastDiscoveredWord)
        assertFalse(vm.uiState.value.wordSearch.allWordsFound)

        // Duplicate ROSE should not increment or flash error
        vm.commitWordSelection(listOf(GridCell(0, 0), GridCell(0, 1), GridCell(0, 2), GridCell(0, 3)))
        assertEquals(1, vm.uiState.value.wordSearch.foundWords.size)
        assertFalse(vm.uiState.value.wordSearch.showMismatchFlash)

        // Wrong selection triggers mismatch flash
        vm.commitWordSelection(listOf(GridCell(2, 1), GridCell(2, 2), GridCell(2, 3)))
        assertTrue(vm.uiState.value.wordSearch.showMismatchFlash)

        // CUTE -> col 0, rows 1..4 (also works in reverse)
        vm.commitWordSelection(listOf(GridCell(4, 0), GridCell(3, 0), GridCell(2, 0), GridCell(1, 0)))
        assertEquals(setOf("ROSE", "CUTE"), vm.uiState.value.wordSearch.foundWords)

        // MINE -> row 1, cols 1..4
        vm.commitWordSelection(listOf(GridCell(1, 1), GridCell(1, 2), GridCell(1, 3), GridCell(1, 4)))
        assertEquals(setOf("ROSE", "CUTE", "MINE"), vm.uiState.value.wordSearch.foundWords)
        assertTrue(vm.uiState.value.wordSearch.allWordsFound)
    }

    @Test
    fun `journey progresses through all 7 steps and restarts cleanly`() {
        val vm = UniverseViewModel()
        assertEquals(UniverseStep.WELCOME, vm.uiState.value.currentStep)

        vm.advanceTo(UniverseStep.WORD_SEARCH)
        vm.advanceTo(UniverseStep.MEMORIES)
        assertTrue(vm.uiState.value.revealedMemoryIds.isEmpty())
        vm.markMemoryRevealed("memory_1")
        vm.markMemoryRevealed("memory_2")
        assertEquals(setOf("memory_1", "memory_2"), vm.uiState.value.revealedMemoryIds)

        vm.advanceTo(UniverseStep.CONFESSION)
        vm.advanceTo(UniverseStep.SURPRISE)
        vm.revealSurprise()
        assertTrue(vm.uiState.value.surpriseRevealed)

        vm.advanceTo(UniverseStep.ORBITS)
        vm.triggerOrbitSuccess()
        assertTrue(vm.uiState.value.orbitAligned)
        assertTrue(vm.uiState.value.showSuccessModal)

        vm.closeSuccessModalAndFinish()
        assertFalse(vm.uiState.value.showSuccessModal)
        assertEquals(UniverseStep.FINAL_SUCCESS, vm.uiState.value.currentStep)

        vm.restartJourney()
        assertEquals(UniverseStep.WELCOME, vm.uiState.value.currentStep)
        assertFalse(vm.uiState.value.surpriseRevealed)
        assertFalse(vm.uiState.value.orbitAligned)
        assertTrue(vm.uiState.value.revealedMemoryIds.isEmpty())
    }

    @Test
    fun `whatsapp phone number normalizes local Indonesian and international formats`() {
        assertEquals("628123456789", WhatsAppLauncher.normalizePhoneNumber("0812-3456-789"))
        assertEquals("628123456789", WhatsAppLauncher.normalizePhoneNumber("+62 812 3456 789"))
        assertEquals("", WhatsAppLauncher.normalizePhoneNumber("   "))
    }
}
