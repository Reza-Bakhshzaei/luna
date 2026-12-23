package com.luna.womenshealth.feature.settings

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.preferences.LunaThemeMode
import androidx.compose.foundation.layout.ColumnScope


@Composable
fun LunaSettingsScreen(
    userName: String,
    themeMode: LunaThemeMode,
    onUserNameChange: (String) -> Unit,
    onThemeModeChange: (LunaThemeMode) -> Unit
) {
    val context = LocalContext.current

    var nameDraft by remember(userName) {
        mutableStateOf(userName)
    }

    var selectedLanguage by remember {
        mutableStateOf(AppLanguage.getLanguage(context))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.settings_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Profile

        SettingsSectionCard(
            title = stringResource(R.string.profile_title),
            description = stringResource(R.string.profile_description)
        ) {
            OutlinedTextField(
                value = nameDraft,
                onValueChange = { nameDraft = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(stringResource(R.string.profile_name_label))
                },
                placeholder = {
                    Text(stringResource(R.string.profile_name_hint))
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onUserNameChange(nameDraft.trim())
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.settings_save))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Appearance

        SettingsSectionCard(
            title = stringResource(R.string.appearance_title),
            description = stringResource(R.string.appearance_description)
        ) {
            ThemeOption(
                title = stringResource(R.string.theme_system),
                selected = themeMode == LunaThemeMode.SYSTEM,
                onClick = {
                    onThemeModeChange(LunaThemeMode.SYSTEM)
                }
            )

            ThemeOption(
                title = stringResource(R.string.theme_light),
                selected = themeMode == LunaThemeMode.LIGHT,
                onClick = {
                    onThemeModeChange(LunaThemeMode.LIGHT)
                }
            )

            ThemeOption(
                title = stringResource(R.string.theme_dark),
                selected = themeMode == LunaThemeMode.DARK,
                onClick = {
                    onThemeModeChange(LunaThemeMode.DARK)
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Language

        SettingsSectionCard(
            title = stringResource(R.string.language),
            description = stringResource(R.string.language_description)
        ) {
            ThemeOption(
                title = stringResource(R.string.language_persian),
                selected = selectedLanguage == AppLanguage.PERSIAN,
                onClick = {
                    selectedLanguage = AppLanguage.PERSIAN
                }
            )

            ThemeOption(
                title = stringResource(R.string.language_english),
                selected = selectedLanguage == AppLanguage.ENGLISH,
                onClick = {
                    selectedLanguage = AppLanguage.ENGLISH
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    AppLanguage.setLanguage(
                        context,
                        selectedLanguage
                    )

                    (context as? Activity)?.recreate()
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.settings_save))
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            content()
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )

        Text(
            text = title,
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}