package com.enjoys.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.enjoys.app.R
import com.enjoys.app.data.auth.AuthManager
import com.enjoys.app.ui.theme.*

@Composable
fun AccountScreen() {
    val isLoggedIn by AuthManager.isLoggedIn.collectAsState()
    val email by AuthManager.email.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        Text(
            stringResource(R.string.account_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(24.dp))

        if (isLoggedIn) {
            LoggedInContent(email = email)
        } else {
            SignInContent(onSignIn = { AuthManager.signIn(context) })
        }
    }
}

@Composable
private fun LoggedInContent(email: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val initial = email?.firstOrNull()?.uppercase() ?: "?"
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Coral, CoralLight))),
            contentAlignment = Alignment.Center
        ) {
            Text(initial, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            email ?: stringResource(R.string.unknown_user),
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            stringResource(R.string.signed_in_with_google),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Bg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.your_loyalty_card),
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.loyalty_card_description),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = { AuthManager.signOut() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true),
        ) {
            Text(stringResource(R.string.sign_out), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Dark)
        }
    }
}

@Composable
private fun SignInContent(onSignIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Coral, CoralLight))),
            contentAlignment = Alignment.Center
        ) {
            Text("?", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            stringResource(R.string.join_enjoys),
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            stringResource(R.string.sign_in_description),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onSignIn,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Coral),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Text(stringResource(R.string.sign_in_with_google), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}
