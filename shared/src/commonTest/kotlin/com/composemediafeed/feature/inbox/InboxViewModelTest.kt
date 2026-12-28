package com.composemediafeed.feature.inbox

import com.composemediafeed.core.model.Notification
import com.composemediafeed.core.testing.FakeCreatorRepository
import com.composemediafeed.core.testing.FakeNotificationRepository
import com.composemediafeed.core.testing.ViewModelTest
import com.composemediafeed.core.testing.testCreator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class InboxViewModelTest : ViewModelTest() {
    private val nora = testCreator("nora")
    private val creators = FakeCreatorRepository(listOf(nora))
    private val viewModel by lazy {
        InboxViewModel(
            FakeNotificationRepository(
                listOf(
                    Notification("antiguo", Notification.Kind.LIKE, nora, createdAt = 1),
                    Notification("nuevo", Notification.Kind.FOLLOW, nora, createdAt = 2),
                ),
            ),
            creators,
        )
    }

    @Test
    fun `ordena los avisos del mas reciente al mas antiguo`() = runTest {
        assertEquals(listOf("nuevo", "antiguo"), viewModel.notifications.filterNotNull().first().map { it.id })
    }

    @Test
    fun `devuelve el seguimiento`() {
        viewModel.followBack(nora)
        assertTrue(creators.creators.value.single().isFollowed)
    }
}
