package com.amka.ubayusuf.ui.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Shield
import com.amka.ubayusuf.data.auth.UsernamePolicy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode

@Composable
fun AuthScreen(
  isFirebaseConfigured: Boolean,
  isBusy: Boolean,
  errorMessage: String?,
  statusMessage: String?,
  currentTheme: ThemeMode,
  currentLanguage: AppLanguage,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSignInEmail: (email: String, password: String) -> Unit,
  onRegisterEmail: (first: String, last: String, username: String, email: String, password: String, phone: String) -> Unit,
  onSignInGoogle: () -> Unit,
  onForgotPassword: (email: String) -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isRegisterMode by rememberSaveable { mutableStateOf(false) }
  var firstName by rememberSaveable { mutableStateOf("") }
  var lastName by rememberSaveable { mutableStateOf("") }
  var username by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var phone by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }
  var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier.fillMaxSize().imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 540.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Quick Language & Theme Bar for immediate LTR/RTL & Light/Dark access
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            val next =
              when (currentLanguage) {
                AppLanguage.ARABIC -> AppLanguage.ENGLISH
                else -> AppLanguage.ARABIC
              }
            onSelectLanguage(next)
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("auth_language_toggle"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Language,
            contentDescription = stringResource(R.string.settings_language),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(8.dp))
          Text(
            if (currentLanguage == AppLanguage.ARABIC) {
              stringResource(R.string.settings_lang_english)
            } else {
              stringResource(R.string.settings_lang_arabic)
            }
          )
        }

        IconButton(
          onClick = {
            val next = if (currentTheme == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
            onSelectTheme(next)
          },
          modifier = Modifier.size(48.dp).testTag("auth_theme_toggle"),
        ) {
          Icon(
            imageVector =
              if (currentTheme == ThemeMode.DARK) Icons.Outlined.LightMode
              else Icons.Outlined.DarkMode,
            contentDescription = stringResource(R.string.settings_theme),
          )
        }
      }

      // Sanctuary Hero Banner
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(176.dp)
            .clip(MaterialTheme.shapes.large),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_family_sanctuary_banner_1796682254340),
          contentDescription = stringResource(R.string.app_tagline),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color.Transparent,
                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f),
                  )
                )
              )
              .padding(20.dp),
          contentAlignment = Alignment.BottomStart,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
              )
            }
            Text(
              text = stringResource(R.string.app_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f),
            )
          }
        }
      }

      if (!isFirebaseConfigured) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("spark_pending_banner"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.auth_spark_banner_title),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
              text = stringResource(R.string.auth_spark_banner_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }

      // Sign In / Create Account Segmented Mode Switch
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = !isRegisterMode,
          onClick = {
            isRegisterMode = false
            localValidationError = null
            onClearFeedback()
          },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.heightIn(min = 48.dp).testTag("auth_tab_sign_in"),
        ) {
          Text(stringResource(R.string.auth_tab_sign_in))
        }
        SegmentedButton(
          selected = isRegisterMode,
          onClick = {
            isRegisterMode = true
            localValidationError = null
            onClearFeedback()
          },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.heightIn(min = 48.dp).testTag("auth_tab_register"),
        ) {
          Text(stringResource(R.string.auth_tab_register))
        }
      }

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.auth_welcome_title),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = stringResource(R.string.auth_welcome_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if (isRegisterMode) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              OutlinedTextField(
                value = firstName,
                onValueChange = {
                  firstName = it
                  localValidationError = null
                },
                label = { Text(stringResource(R.string.auth_first_name)) },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("auth_first_name_input"),
              )
              OutlinedTextField(
                value = lastName,
                onValueChange = {
                  lastName = it
                  localValidationError = null
                },
                label = { Text(stringResource(R.string.auth_last_name)) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("auth_last_name_input"),
              )
            }

            OutlinedTextField(
              value = username,
              onValueChange = {
                username = it
                localValidationError = null
                onClearFeedback()
              },
              label = { Text(stringResource(R.string.auth_username)) },
              supportingText = { Text(stringResource(R.string.auth_username_hint)) },
              leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              modifier = Modifier.fillMaxWidth().testTag("auth_username_input"),
            )
          }

          OutlinedTextField(
            value = email,
            onValueChange = {
              email = it
              localValidationError = null
              onClearFeedback()
            },
            label = { Text(stringResource(R.string.auth_email)) },
            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
          )

          OutlinedTextField(
            value = password,
            onValueChange = {
              password = it
              localValidationError = null
              onClearFeedback()
            },
            label = { Text(stringResource(R.string.auth_password)) },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
              IconButton(
                onClick = { showPassword = !showPassword },
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  imageVector =
                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                  contentDescription = stringResource(R.string.auth_password),
                )
              }
            },
            visualTransformation =
              if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
          )

          if (isRegisterMode) {
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text(stringResource(R.string.auth_phone_optional)) },
              leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth().testTag("auth_phone_input"),
            )
          }

          val activeError = localValidationError ?: errorMessage
          if (!activeError.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().testTag("auth_error_banner"),
            ) {
              Text(
                text = activeError,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          if (!statusMessage.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().testTag("auth_status_banner"),
            ) {
              Text(
                text = statusMessage,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          Button(
            enabled = !isBusy,
            onClick = {
              val trimmedEmail = email.trim()
              if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                localValidationError = context.getString(R.string.auth_err_invalid_email)
                return@Button
              }
              if (password.length < 8) {
                localValidationError = context.getString(R.string.auth_err_short_password)
                return@Button
              }
              if (isRegisterMode && (firstName.isBlank() || lastName.isBlank())) {
                localValidationError = context.getString(R.string.auth_err_missing_name)
                return@Button
              }
              val normalizedUsername = UsernamePolicy.normalize(username)
              if (isRegisterMode && !UsernamePolicy.isValid(normalizedUsername)) {
                localValidationError = context.getString(R.string.auth_err_invalid_username)
                return@Button
              }
              if (!isFirebaseConfigured) {
                localValidationError = context.getString(R.string.auth_err_firebase_unconfigured)
                return@Button
              }
              if (isRegisterMode) {
                onRegisterEmail(
                  firstName.trim(),
                  lastName.trim(),
                  normalizedUsername,
                  trimmedEmail,
                  password,
                  phone.trim(),
                )
              } else {
                onSignInEmail(trimmedEmail, password)
              }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_submit_button"),
          ) {
            if (isBusy) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            } else {
              Text(
                if (isRegisterMode) stringResource(R.string.auth_register_email)
                else stringResource(R.string.auth_sign_in_email)
              )
            }
          }

          if (!isRegisterMode) {
            TextButton(
              enabled = !isBusy,
              onClick = {
                val trimmedEmail = email.trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                  localValidationError = context.getString(R.string.auth_err_invalid_email)
                } else if (!isFirebaseConfigured) {
                  localValidationError = context.getString(R.string.auth_err_firebase_unconfigured)
                } else {
                  onForgotPassword(trimmedEmail)
                }
              },
              modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).testTag("auth_forgot_button"),
            ) {
              Text(stringResource(R.string.auth_forgot_password))
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
              text = stringResource(R.string.auth_or_divider),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
          }

          OutlinedButton(
            enabled = !isBusy,
            onClick = {
              if (!isFirebaseConfigured) {
                localValidationError = context.getString(R.string.auth_err_firebase_unconfigured)
              } else {
                onSignInGoogle()
              }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_google_button"),
          ) {
            Text(stringResource(R.string.auth_continue_google))
          }
        }
      }
    }
  }
}

@Composable
fun ProfileCompletionCard(
  suggestedFirstName: String,
  suggestedLastName: String,
  email: String,
  isBusy: Boolean,
  errorMessage: String?,
  onSubmit: (first: String, last: String, username: String, phone: String) -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var firstName by rememberSaveable { mutableStateOf(suggestedFirstName) }
  var lastName by rememberSaveable { mutableStateOf(suggestedLastName) }
  var username by rememberSaveable { mutableStateOf("") }
  var phone by rememberSaveable { mutableStateOf("") }
  var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

  Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
    Card(
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.auth_register_email),
          style = MaterialTheme.typography.titleLarge,
        )
        if (email.isNotBlank()) {
          Text(
            text = email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OutlinedTextField(
          value = firstName,
          onValueChange = {
            firstName = it
            localValidationError = null
          },
          label = { Text(stringResource(R.string.auth_first_name)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_first_name"),
        )
        OutlinedTextField(
          value = lastName,
          onValueChange = {
            lastName = it
            localValidationError = null
          },
          label = { Text(stringResource(R.string.auth_last_name)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_last_name"),
        )
        OutlinedTextField(
          value = username,
          onValueChange = {
            username = it
            localValidationError = null
          },
          label = { Text(stringResource(R.string.auth_username)) },
          supportingText = { Text(stringResource(R.string.auth_username_hint)) },
          leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_username"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text(stringResource(R.string.auth_phone_optional)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_phone"),
        )
        val shownError = localValidationError ?: errorMessage
        if (!shownError.isNullOrBlank()) {
          Text(
            text = shownError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
        Button(
          enabled = !isBusy && firstName.isNotBlank() && lastName.isNotBlank() && username.isNotBlank(),
          onClick = {
            val normalized = UsernamePolicy.normalize(username)
            if (!UsernamePolicy.isValid(normalized)) {
              localValidationError = context.getString(R.string.auth_err_invalid_username)
              return@Button
            }
            onSubmit(firstName.trim(), lastName.trim(), normalized, phone.trim())
          },
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("complete_profile_submit"),
        ) {
          Text(stringResource(R.string.auth_register_email))
        }
        TextButton(
          onClick = onSignOut,
          modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.gate_sign_out))
        }
      }
    }
  }
}
