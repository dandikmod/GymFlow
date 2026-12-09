package com.gymflow.app.di

import android.content.Context
import androidx.room.Room
import com.gymflow.app.data.database.AppDatabase
import com.gymflow.app.data.database.dao.*
import com.gymflow.app.data.preferences.PreferencesRepository
import com.gymflow.app.data.repository.*
import com.gymflow.app.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ApplicationComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(ApplicationComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "gymflow.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideExerciseDao(database: AppDatabase): ExerciseDao = database.exerciseDao()

    @Provides
    @Singleton
    fun provideWorkoutDao(database: AppDatabase): WorkoutDao = database.workoutDao()

    @Provides
    @Singleton
    fun provideWorkoutExerciseDao(database: AppDatabase): WorkoutExerciseDao = database.workoutExerciseDao()

    @Provides
    @Singleton
    fun provideSetDao(database: AppDatabase): SetDao = database.setDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao = database.userProfileDao()

    @Provides
    @Singleton
    fun provideProgramDao(database: AppDatabase): ProgramDao = database.programDao()

    @Provides
    @Singleton
    fun provideProgramDayDao(database: AppDatabase): ProgramDayDao = database.programDayDao()

    @Provides
    @Singleton
    fun provideProgramExerciseDao(database: AppDatabase): ProgramExerciseDao = database.programExerciseDao()

    @Provides
    @Singleton
    fun providePreferencesRepository(@ApplicationContext context: Context): PreferencesRepository {
        return PreferencesRepository.getInstance(context)
    }

    // Repository bindings
    @Provides
    @Singleton
    fun provideExerciseRepository(exerciseDao: ExerciseDao): ExerciseRepository =
        ExerciseRepositoryImpl(exerciseDao)

    @Provides
    @Singleton
    fun provideWorkoutRepository(
        workoutDao: WorkoutDao,
        workoutExerciseDao: WorkoutExerciseDao,
        setDao: SetDao
    ): WorkoutRepository = WorkoutRepositoryImpl(workoutDao, workoutExerciseDao, setDao)

    @Provides
    @Singleton
    fun provideUserProfileRepository(
        userProfileDao: UserProfileDao,
        preferencesRepository: PreferencesRepository
    ): UserProfileRepository = UserProfileRepositoryImpl(userProfileDao, preferencesRepository)

    @Provides
    @Singleton
    fun provideProgramRepository(
        programDao: ProgramDao,
        programDayDao: ProgramDayDao,
        programExerciseDao: ProgramExerciseDao
    ): ProgramRepository = ProgramRepositoryImpl(programDao, programDayDao, programExerciseDao)

    // Use cases
    @Provides
    @Singleton
    fun provideGenerateProgramUseCase(
        userProfileRepository: UserProfileRepository,
        exerciseRepository: ExerciseRepository,
        programRepository: ProgramRepository
    ): GenerateProgramUseCase = GenerateProgramUseCase(
        userProfileRepository,
        exerciseRepository,
        programRepository
    )

    @Provides
    @Singleton
    fun provideStartWorkoutUseCase(
        workoutRepository: WorkoutRepository,
        programRepository: ProgramRepository
    ): StartWorkoutUseCase = StartWorkoutUseCase(workoutRepository, programRepository)

    @Provides
    @Singleton
    fun provideCompleteWorkoutUseCase(workoutRepository: WorkoutRepository): CompleteWorkoutUseCase =
        CompleteWorkoutUseCase(workoutRepository)

    @Provides
    @Singleton
    fun provideGetStatisticsUseCase(
        workoutRepository: WorkoutRepository,
        exerciseRepository: ExerciseRepository
    ): GetStatisticsUseCase = GetStatisticsUseCase(workoutRepository, exerciseRepository)

    @Provides
    @Singleton
    fun provideSearchExercisesUseCase(exerciseRepository: ExerciseRepository): SearchExercisesUseCase =
        SearchExercisesUseCase(exerciseRepository)

    @Provides
    @Singleton
    fun provideGetExerciseDetailUseCase(exerciseRepository: ExerciseRepository): GetExerciseDetailUseCase =
        GetExerciseDetailUseCase(exerciseRepository)
}