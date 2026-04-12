package fr.solutions.sodalite.stickerprinter.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.AuthUiState
import fr.solutions.sodalite.stickerprinter.presentation.viewmodel.AuthViewModel
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root composable for the authentication flow.
 *
 * Observes [AuthViewModel] state and delegates rendering to the stateless [AuthContent].
 *
 * @param onAuthenticated Callback invoked once login succeeds.
 */
@Composable
fun AuthScreen(onAuthenticated: () -> Unit) {
    val viewModel: AuthViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isAuthenticated) {
        onAuthenticated()
        return
    }

    AuthContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::login,
    )
}

/**
 * Stateless authentication form styled with the deep-navy + cyan design system.
 *
 * @param state         Current [AuthUiState] to render.
 * @param onEmailChange Called when the email field value changes.
 * @param onPasswordChange Called when the password field value changes.
 * @param onLoginClick  Called when the user taps the login CTA.
 * @param modifier      Optional [Modifier].
 */
@Composable
fun AuthContent(
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ColorBackground, ColorBackgroundEnd),
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {

            // ── Logo avatar ───────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(AppShape.full)
                    .background(ColorSurface),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(AppShape.full)
                        .background(ColorPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "NFC",
                        color = ColorOnPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xxl))

            // ── Title ─────────────────────────────────────────────────────
            Text(
                text = "StickerPrinter",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ColorOnBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Connectez-vous pour accéder à l'application",
                style = MaterialTheme.typography.bodySmall,
                color = ColorMuted,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ── Email field ───────────────────────────────────────────────
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                shape = AppShape.lg,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = ColorPrimary,
                    unfocusedBorderColor    = ColorSurface,
                    focusedLabelColor       = ColorPrimary,
                    unfocusedLabelColor     = ColorMuted,
                    focusedTextColor        = ColorOnSurface,
                    unfocusedTextColor      = ColorOnSurface,
                    cursorColor             = ColorPrimary,
                    unfocusedContainerColor = ColorSurfaceElevated,
                    focusedContainerColor   = ColorSurfaceElevated,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            // ── Password field ────────────────────────────────────────────
            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = { Text("Mot de passe") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onLoginClick() }),
                shape = AppShape.lg,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = ColorPrimary,
                    unfocusedBorderColor    = ColorSurface,
                    focusedLabelColor       = ColorPrimary,
                    unfocusedLabelColor     = ColorMuted,
                    focusedTextColor        = ColorOnSurface,
                    unfocusedTextColor      = ColorOnSurface,
                    cursorColor             = ColorPrimary,
                    unfocusedContainerColor = ColorSurfaceElevated,
                    focusedContainerColor   = ColorSurfaceElevated,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // ── Inline error ───────────────────────────────────────────────
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(Spacing.sm + 2.dp))
                Text(
                    text = error,
                    color = ColorError,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(Spacing.xxl))

            // ── CTA button ────────────────────────────────────────────────
            Button(
                onClick = onLoginClick,
                enabled = !state.isLoading,
                shape = AppShape.lg,
                colors = ButtonDefaults.buttonColors(
                    containerColor         = ColorPrimary,
                    contentColor           = ColorOnPrimary,
                    disabledContainerColor = ColorPrimaryDark,
                    disabledContentColor   = ColorOnPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = ColorOnPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = "CONNEXION",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                    )
                }
            }
        }
    }
}
