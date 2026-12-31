package fr.pilmil.sillon

import fr.pilmil.sillon.data.GardenCodec
import fr.pilmil.sillon.data.GardenStore
import fr.pilmil.sillon.data.GardenSyncBridge
import fr.pilmil.sillon.data.PlatformGardenStorage
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.SeedLot
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GardenSyncBridgeTest {
    private class MemoryGardenStorage(var raw: String? = null) : PlatformGardenStorage {
        override fun exists(): Boolean = raw != null

        override fun readText(): String? = raw

        override fun writeTextAtomic(content: String): Boolean {
            raw = content
            return true
        }

        override fun quarantineCorrupt() {
            raw = null
        }
    }

    private fun runSync(block: suspend () -> Unit) {
        var finished = false
        var failure: Throwable? = null
        block.startCoroutine(
            object : Continuation<Unit> {
                override val context = EmptyCoroutineContext

                override fun resumeWith(result: Result<Unit>) {
                    failure = result.exceptionOrNull()
                    finished = true
                }
            },
        )
        assertTrue(finished, "La coroutine de test ne devrait pas rester suspendue")
        failure?.let { throw it }
    }

    @Test
    fun reloadAndUpdateSlotPreservesConcurrentSeedLotAndFrostChanges() = runSync {
        val disk = MemoryGardenStorage()
        val mainStore = GardenStore(disk)
        mainStore.load()
        val staleStore = GardenStore(disk)
        staleStore.load()

        // Le store principal modifie la date de gelée et ajoute un lot de graines sur disque.
        mainStore.updateFrostDate(4, 18)
        val seedLot = SeedLot(
            id = "lot_1",
            vegetableId = "carotte",
            harvestYear = 2025,
            quantityNote = "2 sachets",
        )
        mainStore.addSeedLot(seedLot)

        val firstParcelId = mainStore.load().let {
            (it as fr.pilmil.sillon.data.GardenLoad.Ready).garden.parcels.first().id
        }

        // Le store obsolète place une culture via GardenSyncBridge : rien ne doit être écrasé,
        // et la publication vers SillonApp est faite sous le mutex même si la feuille se ferme.
        GardenSyncBridge.clear()
        val update = GardenSyncBridge.reloadAndUpdateSlot(staleStore, firstParcelId, 0, 0, "radis")
        assertTrue(update.saved)
        assertFalse(update.refused)
        assertEquals(update.garden, GardenSyncBridge.externalUpdates.value)
        GardenSyncBridge.clear()

        val onDisk = GardenCodec.decode(requireNotNull(disk.raw))
        assertEquals(FrostDate(4, 18), onDisk.frostDate)
        assertEquals(listOf("lot_1"), onDisk.seedLots.map { it.id })
        assertEquals("radis", onDisk.parcels.first().getSlot(0, 0)?.vegetableId)
    }

    @Test
    fun reloadAndUpdateSlotRefusesUnreadableOrNewerSchema() = runSync {
        val unreadable = object : PlatformGardenStorage {
            override fun exists(): Boolean = true

            override fun readText(): String? = null

            override fun writeTextAtomic(content: String): Boolean = error("ne doit pas écrire")

            override fun quarantineCorrupt() = error("ne doit pas mettre en quarantaine")
        }
        GardenSyncBridge.clear()
        val refusedUnreadable = GardenSyncBridge.reloadAndUpdateSlot(GardenStore(unreadable), "p1", 0, 0, "radis")
        assertTrue(refusedUnreadable.refused)
        assertFalse(refusedUnreadable.saved)
        assertEquals(null, GardenSyncBridge.externalUpdates.value)

        val newer = MemoryGardenStorage("""{"schemaVersion":99,"id":"g","name":"Future","frostDate":{"month":5,"day":1}}""")
        val refusedNewer = GardenSyncBridge.reloadAndUpdateSlot(GardenStore(newer), "p1", 0, 0, "radis")
        assertTrue(refusedNewer.refused)
        assertFalse(refusedNewer.saved)
        assertTrue(newer.raw!!.contains("\"schemaVersion\":99"))
    }
}
