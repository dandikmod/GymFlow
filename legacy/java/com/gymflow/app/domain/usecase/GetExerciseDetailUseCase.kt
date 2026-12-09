package com.gymflow.app.domain.usecase

import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow

class GetExerciseDetailUseCase(
    private val exerciseRepository: ExerciseRepository
) {

    operator fun invoke(exerciseId: String): Flow<Exercise?> {
        return exerciseRepository.getById(exerciseId)
    }

    suspend fun invokeSync(exerciseId: String): Exercise? {
        return exerciseRepository.getByIdSync(exerciseId)
    }
}