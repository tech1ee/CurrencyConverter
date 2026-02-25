package com.example.testfintech

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.testfintech.ui.ConverterScreen
import com.example.testfintech.ui.ConverterViewModel
import com.example.testfintech.ui.theme.TestfintechTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ConverterViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsState()

            TestfintechTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    ConverterScreen(
                        state = state,
                        onBaseCurrencyChange = viewModel::setBaseCurrency,
                        onTargetCurrencyChange = viewModel::setTargetCurrency,
                        onAmountChange = viewModel::setAmount,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
