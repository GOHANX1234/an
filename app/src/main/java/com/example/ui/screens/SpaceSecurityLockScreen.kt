package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.SpaceViewModel

@Composable
fun SpaceSecurityLockScreen(
    viewModel: SpaceViewModel,
    modifier: Modifier = Modifier
) {
    val savedPin by viewModel.savedPin.collectAsState()
    var inputPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSetupMode by remember { mutableStateOf(savedPin.isNullOrEmpty()) }
    var setupStep by remember { mutableStateOf(1) } // 1: Enter PIN, 2: Confirm PIN
    var firstEnteredPin by remember { mutableStateOf("") }

    // Space/Cosmic Gradient Background
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Deep Slate
            Color(0xFF1E1B4B), // Indigo Midnight
            Color(0xFF020617)  // Obsidian Black
        )
    )

    LaunchedEffect(savedPin) {
        isSetupMode = savedPin.isNullOrEmpty()
        setupStep = 1
        inputPin = ""
        errorMessage = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp),
            modifier = Modifier.fillMaxWidth().widthIn(max = 400.dp)
        ) {
            // Space Logo & Lock Indicator
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0x1F818CF8), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Security Core",
                    tint = Color(0xFF818CF8),
                    modifier = Modifier.size(40.dp)
                )
            }

            // Header Text
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isSetupMode) {
                        if (setupStep == 1) "Create Private Space PIN" else "Confirm Your PIN"
                    } else {
                        "Virtual Space Secure Lock"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = if (isSetupMode) "Secure your cloned applications from prying eyes" else "Enter security passkey to open Virtual Space",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8)
                )
            }

            // PIN Dots Indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 4) {
                    val active = i < inputPin.length
                    val colorAccent = if (errorMessage != null) Color.Red else Color(0xFF818CF8)
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) colorAccent else Color(0x3B94A3B8)
                            )
                    )
                }
            }

            // Error Display
            AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Numeric Keyboard
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val rowModifier = Modifier.fillMaxWidth()
                
                // Keypad Rows
                listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                ).forEach { row ->
                    Row(
                        modifier = rowModifier,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { num ->
                            KeypadButton(text = num, onClick = {
                                if (inputPin.length < 4) {
                                    inputPin += num
                                    errorMessage = null
                                    
                                    // Trigger unlock verification or setup transitions once 4 digits entered
                                    if (inputPin.length == 4) {
                                        handlePinComplete(
                                            pin = inputPin,
                                            isSetup = isSetupMode,
                                            step = setupStep,
                                            expected = savedPin,
                                            firstEnter = firstEnteredPin,
                                            onIncorrect = {
                                                errorMessage = "Incorrect security passcode. Try again."
                                                inputPin = ""
                                            },
                                            onConfirmFail = {
                                                errorMessage = "PINs do not match. Restarting setup."
                                                setupStep = 1
                                                inputPin = ""
                                                firstEnteredPin = ""
                                            },
                                            onConfirmMatch = {
                                                viewModel.setSecurityPin(inputPin)
                                            },
                                            onFirstEnterComplete = {
                                                firstEnteredPin = inputPin
                                                setupStep = 2
                                                inputPin = ""
                                            },
                                            onSuccess = {
                                                viewModel.unlockSpace(inputPin)
                                            }
                                        )
                                    }
                                }
                            })
                        }
                    }
                }

                // Last Row (Clear, 0, Backspace)
                Row(
                    modifier = rowModifier,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Empty spacer or Clear button
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable {
                                inputPin = ""
                                errorMessage = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Clear",
                            color = Color(0xFF94A3B8),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    KeypadButton(text = "0", onClick = {
                        if (inputPin.length < 4) {
                            inputPin += "0"
                            errorMessage = null
                            if (inputPin.length == 4) {
                                handlePinComplete(
                                    pin = inputPin,
                                    isSetup = isSetupMode,
                                    step = setupStep,
                                    expected = savedPin,
                                    firstEnter = firstEnteredPin,
                                    onIncorrect = {
                                        errorMessage = "Incorrect security passcode. Try again."
                                        inputPin = ""
                                    },
                                    onConfirmFail = {
                                        errorMessage = "PINs do not match. Restarting setup."
                                        setupStep = 1
                                        inputPin = ""
                                        firstEnteredPin = ""
                                    },
                                    onConfirmMatch = {
                                        viewModel.setSecurityPin(inputPin)
                                    },
                                    onFirstEnterComplete = {
                                        firstEnteredPin = inputPin
                                        setupStep = 2
                                        inputPin = ""
                                    },
                                    onSuccess = {
                                        viewModel.unlockSpace(inputPin)
                                    }
                                )
                            }
                        }
                    })

                    IconButton(
                        onClick = {
                            if (inputPin.isNotEmpty()) {
                                inputPin = inputPin.dropLast(1)
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = "Backspace",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeypadButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color(0x0A94A3B8))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun handlePinComplete(
    pin: String,
    isSetup: Boolean,
    step: Int,
    expected: String?,
    firstEnter: String,
    onIncorrect: () -> Unit,
    onConfirmFail: () -> Unit,
    onConfirmMatch: () -> Unit,
    onFirstEnterComplete: () -> Unit,
    onSuccess: () -> Unit
) {
    if (isSetup) {
        if (step == 1) {
            onFirstEnterComplete()
        } else {
            if (pin == firstEnter) {
                onConfirmMatch()
            } else {
                onConfirmFail()
            }
        }
    } else {
        if (pin == expected) {
            onSuccess()
        } else {
            onIncorrect()
        }
    }
}
