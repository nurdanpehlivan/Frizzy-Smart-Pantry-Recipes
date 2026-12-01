package com.shelfie.app.presentation.shopping

import app.cash.turbine.test
import com.shelfie.app.domain.model.ShoppingItem
import com.shelfie.app.domain.repository.AccountRepository
import com.shelfie.app.domain.repository.PantryRepository
import com.shelfie.app.domain.repository.ShoppingListRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingListViewModelTest {

    private val garlic = ShoppingItem(id = 7, name = "Sarımsak", amount = "1 baş", createdAt = Instant.EPOCH, fromRecipe = true)
    private val shopping = mockk<ShoppingListRepository> {
        every { observeItems() } returns flowOf(listOf(garlic))
        coEvery { delete(any()) } just runs
        coEvery { addItems(any(), any()) } returns 1
    }
    private val pantry = mockk<PantryRepository> {
        every { observeRemovedItemsSince(any()) } returns flowOf(emptyList())
        every { observePantryItems() } returns flowOf(emptyList())
    }
    private val account = mockk<AccountRepository> { every { account } returns flowOf(null) }
    private val clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC)

    private fun viewModel() = ShoppingListViewModel(shopping, mockk(), pantry, account, clock)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `deleting removes the item and offers an undo`() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.delete(garlic)
            assertEquals(ShoppingEffect.Deleted(garlic), awaitItem())
        }
        coVerify { shopping.delete(7) }
    }

    @Test
    fun `undo puts the same item back, recipe flag included`() = runTest {
        viewModel().restore(garlic)
        coVerify { shopping.addItems(listOf("Sarımsak" to "1 baş"), fromRecipe = true) }
    }
}
