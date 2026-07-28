package com.saveit.app

import com.saveit.app.data.local.dao.TransactionDao
import com.saveit.app.data.repository.ExpenseRepositoryImpl
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock

class ExpenseRepositoryTest {

    private lateinit var transactionDao: TransactionDao
    private lateinit var repository: ExpenseRepositoryImpl

    @Before
    fun setUp() {
        transactionDao = mock(TransactionDao::class.java)
        repository = ExpenseRepositoryImpl(transactionDao)
    }

    @Test
    fun predictCategory_uber_returnsTransport() {
        val category = repository.predictCategory("Uber ride to downtown")
        assertEquals("Transport", category)
    }

    @Test
    fun predictCategory_groceries_returnsFood() {
        val category = repository.predictCategory("Walmart Groceries for the week")
        assertEquals("Food", category)
    }

    @Test
    fun predictCategory_rent_returnsBills() {
        val category = repository.predictCategory("Monthly apartment rent payment")
        assertEquals("Bills", category)
    }

    @Test
    fun predictCategory_netflix_returnsEntertainment() {
        val category = repository.predictCategory("Netflix subscription")
        assertEquals("Entertainment", category)
    }

    @Test
    fun predictCategory_amazon_returnsShopping() {
        val category = repository.predictCategory("Amazon online order")
        assertEquals("Shopping", category)
    }

    @Test
    fun predictCategory_salary_returnsSalary() {
        val category = repository.predictCategory("Monthly Salary Paycheck")
        assertEquals("Salary", category)
    }

    @Test
    fun predictCategory_unknown_returnsOther() {
        val category = repository.predictCategory("Random item xyz")
        assertEquals("Other", category)
    }
}
