package com.gymlog.nativeapp.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymlog.nativeapp.data.local.SetLogEntity
import com.gymlog.nativeapp.data.local.WorkoutDatabase
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.util.SetValidation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** بطاقة تمرين مع آخر أداء محفوظ. */
data class ExerciseCardState(
    val exercise: Exercise,
    val lastSet: SetLogEntity? = null,
)

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = WorkoutDatabase.get(application).workoutDao()
    private val repository = WorkoutRepository(dao)

    private val selectedMuscle = MutableStateFlow<MuscleGroup?>(null)
    val muscleSelection: StateFlow<MuscleGroup?> = selectedMuscle.asStateFlow()

    /** تمارين العضلة المختارة مع آخر أداء محفوظ لكل تمرين. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val muscleExercises: StateFlow<List<ExerciseCardState>> =
        selectedMuscle
            .flatMapLatest { muscle ->
                if (muscle == null) {
                    flowOf(emptyList())
                } else {
                    val exercises = ExerciseCatalog.exercisesFor(muscle)
                    combine(exercises.map { ex ->
                        repository.lastSetFor(ex.id).map { ex to it }
                    }) { pairs ->
                        pairs.map { (ex, last) -> ExerciseCardState(ex, last) }
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** سجل الأداء كاملًا (الأحدث أولًا). */
    val history: StateFlow<List<SetLogEntity>> =
        dao.observeAllSets()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalSets: StateFlow<Int> =
        history.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun selectMuscle(muscle: MuscleGroup?) {
        selectedMuscle.value = muscle
    }

    fun logSet(
        exercise: Exercise,
        weightKg: Double,
        reps: Int,
        note: String? = null,
        onSaved: () -> Unit = {},
        onError: (String) -> Unit = {},
    ) {
        val error = SetValidation.validate(weightKg, reps)
        if (error != null) {
            onError(error)
            return
        }
        viewModelScope.launch {
            repository.logSet(
                exerciseId = exercise.id,
                exerciseNameAr = exercise.nameAr,
                weightKg = weightKg,
                reps = reps,
                note = note?.takeIf { it.isNotBlank() },
            )
            onSaved()
        }
    }

    /** آخر مجموعة مسجّلة لتمرين، تُستخدم في شاشة التفاصيل والحوار. */
    fun lastSetFor(exerciseId: String): StateFlow<SetLogEntity?> =
        repository.lastSetFor(exerciseId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun closeSession() {
        viewModelScope.launch { repository.closeActiveSession(note = null) }
    }

    fun deleteSet(id: Long) {
        viewModelScope.launch { repository.deleteSet(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearAll() }
    }
}
