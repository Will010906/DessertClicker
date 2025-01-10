package com.example.dessertclicker.ui

import androidx.lifecycle.ViewModel
import com.example.dessertclicker.data.Datasource
import com.example.dessertclicker.model.Dessert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.text.get

/**
 * Representa el estado inmutable de la IU del juego Dessert Clicker.
 */
data class DessertClickerUiState(
    val dessertsSold: Int = 0,
    val revenue: Int = 0,
    val currentDessertIndex: Int = 0
)

class DessertClickerViewModel : ViewModel() {

    private val dessertList = Datasource.dessertList

    // Estado privado (MutableStateFlow) que solo el ViewModel puede modificar
    private val _uiState = MutableStateFlow(DessertClickerUiState())

    // Estado público (StateFlow) que la IU observará
    val uiState: StateFlow<DessertClickerUiState> = _uiState.asStateFlow()

    fun onDessertClicked() {
        _uiState.update { currentState ->

            // 1. Obtener los valores del postre actual
            val dessertToShow = dessertList[currentState.currentDessertIndex]
            val updatedRevenue = currentState.revenue + dessertToShow.price
            val updatedDessertsSold = currentState.dessertsSold + 1

            // 2. Determinar el siguiente índice de postre
            val nextDessertIndex = determineDessertToShow(
                dessertList = dessertList,
                dessertsSold = updatedDessertsSold,
                currentDessertIndex = currentState.currentDessertIndex
            )

            // 3. Devolver la nueva instancia de estado inmutable
            currentState.copy(
                revenue = updatedRevenue,
                dessertsSold = updatedDessertsSold,
                currentDessertIndex = nextDessertIndex
            )
        }
    }

    private fun determineDessertToShow(
        dessertList: List<Dessert>,
        dessertsSold: Int,
        currentDessertIndex: Int
    ): Int {
        var nextDessertIndex = currentDessertIndex

        // Itera para encontrar el postre que se debe desbloquear
        for (i in (currentDessertIndex + 1) until dessertList.size) {
            val dessert = dessertList[i]
            if (dessertsSold >= dessert.startProductionAmount) {
                nextDessertIndex = i
            } else {
                break
            }
        }
        return nextDessertIndex
    }
}