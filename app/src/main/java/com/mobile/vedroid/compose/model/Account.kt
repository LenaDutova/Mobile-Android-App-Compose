package com.mobile.vedroid.compose.model

import kotlinx.serialization.Serializable

@Serializable
data class Account (val name: String, val gender: Boolean)

sealed class AccountValidation {

    data class SuccessAccount (val user : Account) : AccountValidation()
    data class ErrorAccount (val errors : Set<AccountError>) : AccountValidation()

    companion object {

        fun validate(name: String, gender: Boolean?): AccountValidation {
            val normalizedName = name.trim()
            val errors = buildSet {
                if (normalizedName.isEmpty()) add(AccountError.EmptyName)
                if (gender == null) add(AccountError.UndefinedGender)
            }
            return if (errors.isEmpty()){
                SuccessAccount(Account(normalizedName, gender!!))
            } else {
                ErrorAccount(errors)
            }
        }
    }

}

sealed interface AccountError {
    data object EmptyName : AccountError
    data object UndefinedGender : AccountError
}