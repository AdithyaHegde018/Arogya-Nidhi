package com.example.arogyanidhi.ui.screens.quiz

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuizState(
    val currentStep: Int = 0,
    val answers: MutableMap<Int, String> = mutableMapOf(),
    val isQuizFinished: Boolean = false,
    val eligibleSchemes: List<String> = emptyList()
)

val quizQuestions = listOf(
    "What is your annual family income?",
    "Do you possess a BPL (Below Poverty Line) card?",
    "What is your primary occupation?",
    "Are you a resident of the state?",
    "Do you have any pre-existing medical conditions?"
)

val quizOptions = listOf(
    listOf("Below 1 Lakh", "1-5 Lakhs", "Above 5 Lakhs"),
    listOf("Yes", "No"),
    listOf("Farmer", "Laborer", "Salaried", "Other"),
    listOf("Yes", "No"),
    listOf("Yes", "No")
)

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuizState())
    val uiState: StateFlow<QuizState> = _uiState.asStateFlow()

    fun answerQuestion(answer: String) {
        val currentState = _uiState.value
        val newAnswers = currentState.answers.toMutableMap()
        newAnswers[currentState.currentStep] = answer
        
        if (currentState.currentStep < quizQuestions.size - 1) {
            _uiState.value = currentState.copy(
                currentStep = currentState.currentStep + 1,
                answers = newAnswers
            )
        } else {
            val eligible = calculateEligibility(newAnswers)
            _uiState.value = currentState.copy(
                answers = newAnswers,
                isQuizFinished = true,
                eligibleSchemes = eligible
            )
        }
    }

    private fun calculateEligibility(answers: Map<Int, String>): List<String> {
        // Decision Tree Logic
        val income = answers[0]
        val isBPL = answers[1] == "Yes"
        val occupation = answers[2]
        
        val schemes = mutableListOf<String>()
        
        if (isBPL) {
            schemes.add("Ayushman Bharat Yojana")
            schemes.add("State BPL Health Scheme")
        }
        
        if (income == "Below 1 Lakh" || income == "1-5 Lakhs") {
            schemes.add("Chief Minister's Health Relief Fund")
        }
        
        if (occupation == "Farmer") {
            schemes.add("Kisan Swasthya Bima")
        }
        
        return schemes.ifEmpty { listOf("General Health Subsidy") }
    }
}
