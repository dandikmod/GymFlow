package com.gymflow.app.domain.usecase

import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.database.entity.MuscleGroup
import com.gymflow.app.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SearchExercisesUseCase(
    private val exerciseRepository: ExerciseRepository
) {

    operator fun invoke(
        query: String = "",
        muscleGroup: MuscleGroup? = null,
        equipment: com.gymflow.app.data.database.entity.Equipment? = null,
        difficulty: com.gymflow.app.data.database.entity.Difficulty? = null,
        isHomeOnly: Boolean = false,
        isGymOnly: Boolean = false,
        favoritesOnly: Boolean = false
    ): Flow<List<Exercise>> {
        if (query.isNotBlank()) {
            return exerciseRepository.searchByName(query)
        }
        return exerciseRepository.getFiltered(
            muscleGroup = muscleGroup,
            equipment = equipment,
            difficulty = difficulty,
            isHomeOnly = isHomeOnly,
            isGymOnly = isGymOnly,
            favoritesOnly = favoritesOnly
        )
    }
}