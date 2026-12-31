package com.d9tilov.moneymanager.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import com.d9tilov.moneymanager.shared.auth.SignInActions
import com.d9tilov.moneymanager.shared.auth.SignInScreen
import platform.UIKit.UIViewController

fun mainViewController(actions: SignInActions): UIViewController =
    ComposeUIViewController {
        MaterialTheme {
            Surface {
                SignInScreen(actions)
            }
        }
    }

fun firebaseConfigurationViewController(): UIViewController =
    ComposeUIViewController {
        MaterialTheme {
            Surface {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Firebase configuration is required to sign in.")
                }
            }
        }
    }

fun signedInViewController(onSignOut: () -> Unit): UIViewController =
    ComposeUIViewController {
        MaterialTheme {
            Surface {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Signed in")
                        TextButton(onClick = onSignOut) { Text("Sign out") }
                    }
                }
            }
        }
    }
