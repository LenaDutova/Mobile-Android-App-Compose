package com.mobile.vedroid.compose.ui.compose

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.mobile.vedroid.compose.R
import com.mobile.vedroid.compose.model.Account
import com.mobile.vedroid.compose.model.AccountError
import com.mobile.vedroid.compose.model.AccountValidation
import com.mobile.vedroid.compose.ui.theme.MobileAndroidAppComposeTheme
import kotlinx.coroutines.launch

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun FragmentReturning(
    returningInClick: (Account) -> Unit = { Log.d("VEDRO_ID", "FragmentReturning: click from returning screen")}
){
    val context = LocalContext.current
    val options = listOf(
        context.getString(R.string.toggle_sex_man),
        context.getString(R.string.toggle_sex_not_defined),
        context.getString(R.string.toggle_sex_woman)
    )

    var name by rememberSaveable { mutableStateOf("") }
    var sex by rememberSaveable { mutableIntStateOf (1) }

    val snackbarHostState  = remember { SnackbarHostState() }
    val coroutineScope  = rememberCoroutineScope()

    val getGender: (Int) -> Boolean? = { sex ->
        when (sex) {
            0 -> true
            2 -> false
            else -> null
        }
    }

    val isNameError = name.trim().isEmpty()

    val logInClick:() -> Unit = {
        when (val result  = AccountValidation.validate(name, getGender(sex))) {
            is AccountValidation.SuccessAccount -> {
                returningInClick (result.user) // Return to Start new account
            }
            is AccountValidation.ErrorAccount -> {
                val isNameError = AccountError.EmptyName in result.errors
                val isGenderError = AccountError.UndefinedGender in result.errors
                coroutineScope.launch {
                    val message = buildString {
                        append(context.getString(R.string.text_please))
                        if (isNameError) append(context.getString(R.string.text_no_name))
                        if (isGenderError) append(context.getString(R.string.text_no_gender))
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost ( hostState = snackbarHostState ) },
        modifier = Modifier.fillMaxSize()
    ){ innerPadding ->
        ConstraintLayout (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        )  {
            val(textField, button, buttonGroup) = createRefs()

            OutlinedTextField (
                value = name,
                onValueChange = { name = it },
                label = {
                    Text(stringResource(R.string.et_enter_name))
                },
                placeholder = {
                    Text(stringResource(R.string.et_enter_name))
                },
                isError = isNameError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),

                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("registration-name") // add tag to find view in tests
                    .constrainAs(textField) {
                        bottom.linkTo(buttonGroup.top, margin = 16.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier
                .testTag("registration-gender-options")
                .constrainAs(buttonGroup) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            ){
                options.forEachIndexed {index, label ->
                    SegmentedButton(
                        modifier = Modifier.testTag(
                            when (index) {
                                0 -> "registration-gender-man"
                                2 -> "registration-gender-woman"
                                else -> "registration-gender-undefined"
                            }
                        ),
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size
                        ),
                        icon = {},
                        onClick = { sex = index },
                        selected = index == sex,
                    ) {
                        Text(label)
                    }
                }
            }

            Button (
                onClick = logInClick,
                modifier = Modifier
                    .testTag("registration-submit")
                    .constrainAs(button) {
                        top.linkTo(buttonGroup.bottom, 16.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
            ) {
                Text(stringResource(R.string.btn_register))
            }
        }
    }
}

@Preview(
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    name = "Light"
)
@Preview(
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark"
)
@Composable
private fun PreviewFragmentReturning(){
    MobileAndroidAppComposeTheme (dynamicColor = false) {
        FragmentReturning()
    }
}