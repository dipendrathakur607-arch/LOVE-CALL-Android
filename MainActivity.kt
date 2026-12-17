package com.lovecall.app

import android.os.Bundle
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent { LoveCallApp() }
    }
}

@Composable
fun LoveCallApp() {
    val activity = LocalContext.current as Activity
    val auth = remember { FirebaseAuth.getInstance() }
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("Phone number country code ke saath likhein, jaise +9665XXXXXXXX") }
    var busy by remember { mutableStateOf(false) }
    val user = auth.currentUser

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("LOVE CALL ❤️", style = MaterialTheme.typography.headlineLarge)
                Text("Audio • Video • Chat", style = MaterialTheme.typography.titleMedium)
                if (user == null) {
                    Text("Phone number se login", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it },
                        label = { Text("Phone number (+966...)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        enabled = phone.startsWith("+") && !busy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            busy = true
                            val options = PhoneAuthOptions.newBuilder(auth)
                                .setPhoneNumber(phone.trim())
                                .setTimeout(60L, TimeUnit.SECONDS)
                                .setActivity(activity)
                                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                    override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                                        auth.signInWithCredential(credential).addOnCompleteListener {
                                            busy = false
                                            message = if (it.isSuccessful) "Login successful!" else (it.exception?.localizedMessage ?: "Login failed")
                                        }
                                    }
                                    override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                                        busy = false
                                        message = e.localizedMessage ?: "OTP send nahi hua"
                                    }
                                    override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                                        verificationId = id
                                        busy = false
                                        message = "OTP bhej diya gaya. SMS ka code neeche likhein."
                                    }
                                }).build()
                            PhoneAuthProvider.verifyPhoneNumber(options)
                        }
                    ) { Text(if (busy) "Please wait..." else "Send OTP") }

                    if (verificationId != null) {
                        OutlinedTextField(
                            value = code, onValueChange = { code = it },
                            label = { Text("OTP code") }, modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            enabled = code.length >= 6,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val credential = com.google.firebase.auth.PhoneAuthProvider
                                    .getCredential(verificationId!!, code.trim())
                                auth.signInWithCredential(credential).addOnCompleteListener {
                                    message = if (it.isSuccessful) "Login successful!" else (it.exception?.localizedMessage ?: "OTP incorrect")
                                }
                            }
                        ) { Text("Verify OTP") }
                    }
                } else {
                    Text("Welcome!", style = MaterialTheme.typography.headlineSmall)
                    Text("Logged in: ${user.phoneNumber ?: "Phone user"}")
                    Text("Chat, audio call aur video call ke modules yahan connect honge.")
                    Button(onClick = { auth.signOut(); verificationId = null }) { Text("Logout") }
                }
                HorizontalDivider()
                Text(message)
                Text(
                    "Note: OTP ke liye Firebase project configuration aur Phone provider setup zaroori hai. " +
                    "Calling abhi UI placeholder hai; real audio/video ke liye WebRTC + signaling/TURN server setup karna hoga.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

