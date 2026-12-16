
package com.example.rateyourbook.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rateyourbook.ui.theme.BackgroundPink
import com.example.rateyourbook.ui.theme.OnSeafoamGreen
import com.example.rateyourbook.ui.theme.SeafoamGreen
import com.example.rateyourbook.ui.theme.SeafoamGreenDark

@Composable
fun EditProfileScreen(
    username: String,
    description: String,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editedUsername by remember(username) {
        mutableStateOf(username)
    }

    var editedDescription by remember(description) {
        mutableStateOf(description)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = OnSeafoamGreen
                )
            }

            Text(
                text = "Edit Profile",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = OnSeafoamGreen
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Surface(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.CenterHorizontally),
            shape = RoundedCornerShape(50.dp),
            color = SeafoamGreen
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile picture",
                tint = OnSeafoamGreen,
                modifier = Modifier.padding(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Username",
            fontWeight = FontWeight.SemiBold,
            color = OnSeafoamGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = editedUsername,
            onValueChange = { editedUsername = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SeafoamGreenDark,
                unfocusedBorderColor = SeafoamGreen
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "About me",
            fontWeight = FontWeight.SemiBold,
            color = OnSeafoamGreen
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = editedDescription,
            onValueChange = { editedDescription = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SeafoamGreenDark,
                unfocusedBorderColor = SeafoamGreen
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onSave(
                    editedUsername.trim(),
                    editedDescription.trim()
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = editedUsername.isNotBlank(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SeafoamGreenDark
            )
        ) {
            Text(
                text = "Save changes",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}
