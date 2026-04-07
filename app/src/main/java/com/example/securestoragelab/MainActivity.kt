package com.example.securestoragelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.securestoragelab.ui.theme.SecureStorageLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SecureStorageLabTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StorageDemoScreen()
                }
            }
        }
    }
}

@Composable
fun StorageDemoScreen(viewModel: StorageViewModel = viewModel()) {
    var sharedPrefsText by remember { mutableStateOf("") }
    var dataStoreText by remember { mutableStateOf("") }
    var plainText by remember { mutableStateOf("") }
    var encryptedText by remember { mutableStateOf("") }
    var decryptedText by remember { mutableStateOf("") }

    val savedEmail by viewModel.emailFlow.collectAsState(initial = null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ========== SharedPreferences ==========
        Text("SharedPreferences", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = sharedPrefsText,
            onValueChange = { sharedPrefsText = it },
            label = { Text("Имя пользователя") },
            modifier = Modifier.fillMaxWidth()
        )
        Row {
            Button(onClick = { viewModel.saveUsernameSharedPrefs(sharedPrefsText) }) {
                Text("Сохранить в SharedPrefs")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                sharedPrefsText = viewModel.loadUsernameSharedPrefs() ?: ""
            }) {
                Text("Загрузить из SharedPrefs")
            }
        }

        // ========== DataStore ==========
        Text("DataStore", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = dataStoreText,
            onValueChange = { dataStoreText = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Row {
            Button(onClick = { viewModel.saveEmailDataStore(dataStoreText) }) {
                Text("Сохранить в DataStore")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { dataStoreText = savedEmail ?: "" }) {
                Text("Загрузить из DataStore")
            }
        }
        Text("Текущий email: ${savedEmail ?: "не задан"}")

        Divider()

        // ========== Tink + Keystore ==========
        Text("Шифрование (Tink + Android Keystore)", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = plainText,
            onValueChange = { plainText = it },
            label = { Text("Текст для шифрования") },
            modifier = Modifier.fillMaxWidth()
        )
        Row {
            Button(onClick = {
                encryptedText = viewModel.encryptData(plainText)
            }) {
                Text("Зашифровать")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                decryptedText = viewModel.decryptData(encryptedText)
            }) {
                Text("Расшифровать")
            }
        }
        if (encryptedText.isNotEmpty()) {
            Text("Зашифровано: $encryptedText")
        }
        if (decryptedText.isNotEmpty()) {
            Text("Расшифровано: $decryptedText")
        }
    }
}