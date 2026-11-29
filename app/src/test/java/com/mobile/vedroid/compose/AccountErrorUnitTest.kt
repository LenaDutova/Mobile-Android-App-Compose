package com.mobile.vedroid.compose

import com.mobile.vedroid.compose.model.AccountError
import com.mobile.vedroid.compose.model.AccountValidation
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

// https://developer.android.com/studio/test/test-in-android-studio
// https://developer.android.com/training/testing/local-tests
class AccountErrorUnitTest {

    private var validation : AccountValidation? = null

    @Before
    fun initBlankInput (){
        validation = AccountValidation.validate(" \t\n ", null)
    }

    @After
    fun removeBlankInput (){
        validation = null
    }

    @Test
    fun checkingForAnError(){
        assertTrue(validation is AccountValidation.ErrorAccount)
        assertEquals(
            setOf(AccountError.EmptyName, AccountError.UndefinedGender),
            (validation as AccountValidation.ErrorAccount).errors
        )
    }

    @Test
    fun rejectsBlankNames(){
        assertEquals(
            setOf(AccountError.EmptyName),
            (AccountValidation.validate(" \t  \n ", true) as AccountValidation.ErrorAccount).errors
        )
        assertEquals(
            setOf(AccountError.EmptyName),
            (AccountValidation.validate("", true) as AccountValidation.ErrorAccount).errors
        )
        assertFalse(
            AccountValidation.validate("\nAnna  ", false) is AccountValidation.ErrorAccount
        )
        assertFalse(
            AccountValidation.validate("  Bob\t", true) is AccountValidation.ErrorAccount
        )
    }

    @Test
    fun rejectsUndefinedGender() {
        assertTrue(
            AccountError.UndefinedGender in (AccountValidation.validate("", null) as AccountValidation.ErrorAccount).errors
        )
        assertFalse(
            AccountValidation.validate("\nAnna  ", false) is AccountValidation.ErrorAccount
        )
        assertFalse(
            AccountValidation.validate("  Bob\t", true) is AccountValidation.ErrorAccount
        )
    }
}