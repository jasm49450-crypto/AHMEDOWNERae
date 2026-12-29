package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BaytnaDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.BillType
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.data.repository.LocalBaytnaRepository
import com.example.ui.i18n.stringsFor
import com.example.util.Formatters
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BaytnaTest {

    private lateinit var db: BaytnaDatabase
    private lateinit var repository: LocalBaytnaRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BaytnaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocalBaytnaRepository(db.baytnaDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name is configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("بيتنا | BAYTNA", context.getString(R.string.app_name))
    }

    @Test
    fun `ensureDefaultHousehold seeds family and owner for immediate use without login`() = runBlocking {
        repository.ensureDefaultHousehold(isArabic = true)
        val families = repository.observeFamilies().first()
        assertEquals(1, families.size)
        val members = repository.observeMembers(families.first().id).first()
        assertEquals(1, members.size)
        assertEquals("owner", members.first().role)
    }

    @Test
    fun `local repository persists expenses budgets bills and audit logs`() = runBlocking {
        repository.ensureDefaultHousehold(isArabic = true)
        val family = repository.observeFamilies().first().first()

        repository.addExpense(
            family = family,
            actorMemberId = LocalBaytnaRepository.DEFAULT_OWNER_ID,
            actorName = "أحمد",
            title = "مسواك الأسبوع",
            description = "خضروات وفواكه",
            amountIqd = 75_000L,
            category = ExpenseCategory.GROCERIES,
            paymentMethod = PaymentMethod.CASH,
            expenseDateMillis = 1766995200000L
        ).getOrThrow()

        repository.saveBudget(
            family = family,
            actorName = "أحمد",
            monthKey = "2026-12",
            totalLimitIqd = 1_500_000L,
            categoryLimits = mapOf(ExpenseCategory.GROCERIES.name to 400_000L)
        ).getOrThrow()

        repository.addBill(
            family = family,
            actorName = "أحمد",
            title = "المولدة",
            billType = BillType.ELECTRICITY,
            amountIqd = 60_000L,
            dueDateMillis = 1767081600000L,
            recurringMonthly = true,
            notes = ""
        ).getOrThrow()

        val bill = repository.observeBills(family.id).first().first()
        repository.markBillPaid(
            family = family,
            actorMemberId = LocalBaytnaRepository.DEFAULT_OWNER_ID,
            actorName = "أحمد",
            bill = bill,
            alsoRecordAsExpense = true
        ).getOrThrow()

        val expenses = repository.observeExpenses(family.id).first()
        val budgets = repository.observeBudgets(family.id).first()
        val updatedBills = repository.observeBills(family.id).first()
        val logs = repository.observeActivityLogs(family.id).first()

        assertEquals(2, expenses.size)
        assertEquals(1_500_000L, budgets.first().totalLimitIqd)
        assertTrue(updatedBills.first().paid)
        assertEquals(5, logs.size)
    }

    @Test
    fun `formatIqd formats Arabic and English currencies accurately`() {
        assertEquals("150,000 د.ع", Formatters.formatIqd(150_000L, AppLanguage.AR))
        assertEquals("150,000 IQD", Formatters.formatIqd(150_000L, AppLanguage.EN))
    }

    @Test
    fun `shiftMonthKey handles year boundaries cleanly`() {
        assertEquals("2027-01", Formatters.shiftMonthKey("2026-12", 1))
        assertEquals("2026-11", Formatters.shiftMonthKey("2026-12", -1))
        assertEquals("2025-12", Formatters.shiftMonthKey("2026-01", -1))
    }

    @Test
    fun `buildCsvReport includes UTF-8 BOM and expense rows`() {
        val strings = stringsFor(AppLanguage.AR)
        val expense = Expense(
            id = "e1",
            title = "فاتورة الكهرباء",
            amountIqd = 85_000L,
            category = ExpenseCategory.ELECTRICITY.name,
            paymentMethod = PaymentMethod.ZAIN_CASH.name,
            createdByName = "أحمد",
            expenseDateMillis = 1766995200000L,
            monthKey = "2026-12"
        )
        val csv = Formatters.buildCsvReport(
            familyName = "عائلة أحمد",
            monthKey = "2026-12",
            expenses = listOf(expense),
            budget = null,
            bills = emptyList(),
            shoppingItems = emptyList(),
            strings = strings
        )
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("فاتورة الكهرباء"))
        assertTrue(csv.contains("85000"))
    }
}
