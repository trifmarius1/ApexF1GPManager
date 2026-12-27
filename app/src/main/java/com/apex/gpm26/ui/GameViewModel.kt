package com.apex.gpm26.ui

import android.app.Application
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apex.gpm26.ApexApp
import com.apex.gpm26.career.CareerController
import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.FacilityType
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.MarketOffer
import com.apex.gpm26.model.RaceOrders
import com.apex.gpm26.model.RdDepartment
import com.apex.gpm26.sim.PracticeFocus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as ApexApp).repository
    private var controller: CareerController? = null
    private var raceJob: Job? = null

    private val _career = MutableStateFlow<CareerState?>(null)
    val career: StateFlow<CareerState?> = _career.asStateFlow()

    private val _race = MutableStateFlow<LiveRaceSnapshot?>(null)
    val race: StateFlow<LiveRaceSnapshot?> = _race.asStateFlow()

    private val _message = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val message = _message.asSharedFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    val hasCareer: Boolean get() = controller != null

    init {
        viewModelScope.launch {
            val loaded = repo.load()
            if (loaded != null) {
                controller = CareerController(loaded)
                _career.value = loaded
            }
        }
    }

    fun newCareer(teamId: String) {
        val created = CareerFactory.newCareer(teamId)
        controller = CareerController(created)
        publish(created)
        persist()
    }

    fun acceptDisclaimer() = mutate { it.acceptDisclaimer() }
    fun completeTutorial() = mutate { it.completeTutorial() }
    fun startWeekend() {
        mutate { it.startWeekend() }
        _race.value = null
    }
    fun runPractice(session: Int, focus: PracticeFocus) = mutate { it.runPractice(session, focus) }
    fun runQualifying(session: Int) = work {
        val c = controller ?: return@work
        withContext(Dispatchers.Default) { c.runQualifying(session) }
        publish(c.state)
        persist()
        haptic()
    }
    fun prepareRace() {
        mutate { it.prepareRace() }
        _race.value = controller?.state?.weekend?.race
    }
    fun closePodium() = mutate { it.closePodium() }
    fun finishDebrief() = mutate { it.finishDebrief() }
    fun nextRound() {
        val c = controller ?: return
        val weekend = c.state.weekend
        if (weekend == null) {
            viewModelScope.launch { _message.emit("No debrief to leave.") }
            return
        }
        if (c.state.currentRound >= 24) {
            mutate { it.finishDebrief() }
            viewModelScope.launch { _message.emit("Season complete. The championship is closed.") }
            return
        }
        mutate { it.advanceToNextRound() }
    }

    fun applyRoster(raw: String): String {
        val parsed = com.apex.gpm26.roster.RosterImporter.parse(raw)
        if (!parsed.ok) return parsed.errors.joinToString().ifBlank { "Roster could not be read." }
        val c = controller ?: return "Start a career before applying a roster."
        val (next, msg) = c.applyImportedRoster(parsed.teams, parsed.drivers)
        publish(next)
        persist()
        viewModelScope.launch { _message.emit(msg) }
        return msg
    }
    fun focusRd(dept: RdDepartment) = mutate { it.focusRd(dept) }
    fun upgradeRd(dept: RdDepartment) = mutateMsg { it.upgradeRd(dept) }
    fun upgradeFacility(type: FacilityType) = mutateMsg { it.upgradeFacility(type) }
    fun replaceComponent(driverId: String, component: String) = mutate { it.replaceComponent(driverId, component) }
    fun setOrders(driverId: String, orders: RaceOrders) = mutate { it.setOrders(driverId, orders) }
    fun setWing(wing: Int) = mutate { it.setWing(wing) }
    fun setReduceMotion(v: Boolean) = mutate { it.setReduceMotion(v) }
    fun setHaptics(v: Boolean) = mutate { it.setHaptics(v) }
    fun setRaceSpeed(v: Int) = mutate { it.setRaceSpeed(v) }
    fun signSponsor(id: String) = mutate { it.signSponsor(id) }

    fun negotiate(offer: MarketOffer) {
        val c = controller ?: return
        val (_, result) = c.negotiate(offer)
        publish(c.state)
        persist()
        viewModelScope.launch { _message.emit(result.message) }
    }

    fun startLiveRace() {
        val c = controller ?: return
        if (c.liveRace == null) c.prepareRace()
        publish(c.state)
        _race.value = c.state.weekend?.race
        raceJob?.cancel()
        raceJob = viewModelScope.launch(Dispatchers.Default) {
            while (isActive) {
                val speed = c.state.raceSpeed.coerceIn(1, 16)
                val ticks = when (speed) {
                    1 -> 1
                    2 -> 2
                    4 -> 6
                    8 -> 16
                    else -> 28
                }
                val snap = c.tickRace(ticks)
                _race.value = snap
                _career.value = c.state
                if (snap.finished) {
                    persist()
                    haptic()
                    break
                }
                val frame = if (c.state.reduceMotion) 48L else 16L
                delay(frame)
            }
        }
    }

    fun pauseRace() {
        raceJob?.cancel()
        raceJob = null
    }

    fun simulateToEnd() = completeRace {}

    fun completeRace(onDone: () -> Unit = {}) = work {
        raceJob?.cancel()
        raceJob = null
        val c = controller ?: return@work
        withContext(Dispatchers.Default) { c.finishRace() }
        _race.value = c.state.weekend?.race
        publish(c.state)
        persist()
        haptic()
        withContext(Dispatchers.Main) { onDone() }
    }

    fun deleteCareer() {
        raceJob?.cancel()
        controller = null
        _career.value = null
        _race.value = null
        viewModelScope.launch { repo.deleteAll() }
    }

    override fun onCleared() {
        super.onCleared()
        raceJob?.cancel()
        persist()
    }

    private fun mutate(block: (CareerController) -> CareerState) {
        val c = controller ?: return
        publish(block(c))
        persist()
    }

    private fun mutateMsg(block: (CareerController) -> Pair<CareerState, String>) {
        val c = controller ?: return
        val (s, msg) = block(c)
        publish(s)
        persist()
        viewModelScope.launch { _message.emit(msg) }
    }

    private fun work(block: suspend () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            try {
                block()
            } finally {
                _busy.value = false
            }
        }
    }

    private fun publish(state: CareerState) {
        _career.value = state
    }

    private fun persist() {
        val s = controller?.state ?: return
        viewModelScope.launch { repo.save(s.copy(lastSavedAt = System.currentTimeMillis())) }
    }

    private fun haptic() {
        val s = controller?.state ?: return
        if (!s.haptics) return
        val mgr = getApplication<Application>().getSystemService(VibratorManager::class.java) ?: return
        mgr.defaultVibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
