package com.gymlog.nativeapp.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymlog.nativeapp.data.local.SetLogEntity
import com.gymlog.nativeapp.data.local.WorkoutDatabase
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.domain.WorkoutStats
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

/** بطاقة تمرين مع آخر أداء وإجمالي العدد والكيلو. */
data class ExerciseCardState(
    val exercise: Exercise,
    val lastSet: SetLogEntity? = null,
    val stats: WorkoutStats = WorkoutStats.Empty,
    val todayStats: WorkoutStats = WorkoutStats.Empty,
)

/** حالة الجلسة المفتوحة: إجمالي العدات والكيلو والتمرين الأول المفتوح. */
data class ActiveSessionState(
    val active: Boolean = false,
    val startedAt: Long? = null,
    val stats: WorkoutStats = WorkoutStats.Empty,
    val entries: List<SetLogEntity> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = WorkoutDatabase.get(application).workoutDao()
    private val repository = WorkoutRepository(dao)

    private val selectedMuscle = MutableStateFlow<MuscleGroup?>(null)
    val muscleSelection: StateFlow<MuscleGroup?> = selectedMuscle.asStateFlow()

    val muscleExercises: StateFlow<List<ExerciseCardState>> =
        selectedMuscle
            .flatMapLatest { muscle ->
                if (muscle == null) {
                    flowOf(emptyList())
                } else {
                    val exercises = ExerciseCatalog.exercisesFor(muscle)
                    val startOfDay = java.util.Calendar.getInstance().apply {
                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    combine(exercises.map { ex ->
                        combine(
                            repository.lastSetFor(ex.id),
                            repository.statsFor(ex.id),
                            repository.historyFor(ex.id),
                        ) { last, stats, logs ->
                            val today = WorkoutStats.from(
                                logs.filter { it.createdAt >= startOfDay }.map { it.toDomain() },
                            )
                            ExerciseCardState(ex, last, stats, today)
                        }
                    }.toList()) { cards: Array<ExerciseCardState> ->
                        cards.toList()
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val history: StateFlow<List<SetLogEntity>> =
        dao.observeAllSets()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalStats: StateFlow<WorkoutStats> =
        history.map { logs -> WorkoutStats.from(logs.map { it.toDomain() }) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutStats.Empty)

    val activeSession: StateFlow<ActiveSessionState> =
        dao.observeActiveSession().map { session ->
            if (session == null) {
                ActiveSessionState()
            } else {
                ActiveSessionState(
                    active = true,
                    startedAt = session.startedAt,
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActiveSessionState())

    /** عدات وكيلو الجلسة الحالية، محدّثة فورًا مع كل مجموعة جديدة. */
    val sessionStats: StateFlow<WorkoutStats> =
        dao.observeActiveSession()
            .flatMapLatest { session ->
                if (session == null) {
                    flowOf(WorkoutStats.Empty)
                } else {
                    dao.observeSessionSets(session.id).map { logs ->
                        WorkoutStats.from(logs.map { it.toDomain() })
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutStats.Empty)

    fun selectMuscle(muscle: MuscleGroup?) {
        selectedMuscle.value = muscle
    }

    fun lastSetFor(exerciseId: String): StateFlow<SetLogEntity?> =
        repository.lastSetFor(exerciseId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun statsFor(exerciseId: String): StateFlow<WorkoutStats> =
        repository.statsFor(exerciseId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutStats.Empty)

    /** عدات وكيلو «اليوم» فقط لتمرين. */
    fun todayStatsFor(exerciseId: String): StateFlow<WorkoutStats> =
        repository.historyFor(exerciseId)
            .map { logs ->
                val startOfDay = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }.timeInMillis
                WorkoutStats.from(logs.filter { it.createdAt >= startOfDay }.map { it.toDomain() })
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutStats.Empty)

    fun historyFor(exerciseId: String): StateFlow<List<SetLogEntity>> =
        repository.historyFor(exerciseId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * يحفظ مجموعة. ينشئ جلسة تلقائيًا إن لم توجد جلسة مفتوحة،
     * حتى تتراكم عدات وكيلو الجلسة من أول ضغطة.
     */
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

    /** يغلق الجلسة الحالية مع بدء جلسة جديدة عند المجموعة التالية. */
    fun finishSession(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.closeActiveSession(note = null)
            onDone()
        }
    }

    fun deleteSet(id: Long) {
        viewModelScope.launch { repository.deleteSet(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearAll() }
    }

    private fun SetLogEntity.toDomain() = com.gymlog.nativeapp.domain.LoggedSet(
        exerciseId = exerciseId,
        weightKg = weightKg,
        reps = reps,
        timestamp = createdAt,
        note = note,
    )
}

