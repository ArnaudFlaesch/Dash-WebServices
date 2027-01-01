package com.dash.cashmanager.adapter.outbound.persistence

import com.dash.utils.SqlData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@SpringBootTest
@SqlData
class ExpenseRepositoryTests {
    @Autowired
    private lateinit var expenseRepository: ExpenseRepository

    // The label is loaded lazily, so it must be read in the transaction that loaded the expense
    @Test
    @Transactional
    fun testExpenses() {
        val expenseList = expenseRepository.findAll()
        assertEquals(4, expenseList.size)
        assertNotNull(expenseList[0].id)
        assertEquals(100.0f, expenseList[0].amount)
        assertEquals(LocalDate.parse("2022-04-01"), expenseList[0].expenseDate)
        assertEquals("Courses", expenseList[0].label.label)
    }
}
