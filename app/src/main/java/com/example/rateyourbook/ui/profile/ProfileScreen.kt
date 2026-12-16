
package com.example.rateyourbook.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rateyourbook.R
import com.example.rateyourbook.ui.theme.BackgroundPink
import com.example.rateyourbook.ui.theme.OnSeafoamGreen
import com.example.rateyourbook.ui.theme.SeafoamGreen
import com.example.rateyourbook.ui.theme.SeafoamGreenDark

@Composable
fun ProfileScreen(
    email: String = "user@example.com",
    username: String = "Book Lover",
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by rememberSaveable {
        mutableStateOf("Library")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(32.dp))

        // Top buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onLogout,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeafoamGreenDark
                )
            ) {
                Text("Log out", color = Color.White)
            }

            Surface(
                shape = CircleShape,
                color = SeafoamGreen
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit profile",
                    tint = OnSeafoamGreen,
                    modifier = Modifier
                        .clickable { }
                        .padding(12.dp)
                        .size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Profile picture
        Surface(
            modifier = Modifier.size(100.dp),
            shape = CircleShape,
            color = SeafoamGreen
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile picture",
                tint = OnSeafoamGreen,
                modifier = Modifier.padding(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = username,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = OnSeafoamGreen
        )

        Text(
            text = email,
            fontSize = 14.sp,
            color = OnSeafoamGreen.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Profile statistics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProfileStat("12", "Books")
            ProfileStat("18", "Friends")
            ProfileStat("53", "Following")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Description
        Text(
            text = "A little bit about me",
            fontSize = 14.sp,
            color = OnSeafoamGreen,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "I love books and discovering new stories. " +
                    "Here to keep track of my reading journey!",
            fontSize = 14.sp,
            color = OnSeafoamGreen.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Library / Activity tabs
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            ProfileTab(
                text = "Library",
                selected = selectedSection == "Library",
                modifier = Modifier.weight(1f),
                onClick = { selectedSection = "Library" }
            )

            ProfileTab(
                text = "Activity",
                selected = selectedSection == "Activity",
                modifier = Modifier.weight(1f),
                onClick = { selectedSection = "Activity" }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (selectedSection == "Library") {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Books",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSeafoamGreen
                )

                Text(
                    text = "See all  >",
                    fontSize = 13.sp,
                    color = SeafoamGreenDark
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BookCover(
                    image = R.drawable.book_1984,
                    title = "1984",
                    author = "George Orwell"
                )

                BookCover(
                    image = R.drawable.book_dune,
                    title = "Dune",
                    author = "Frank Herbert"
                )

                BookCover(
                    image = R.drawable.book_demons,
                    title = "Demons",
                    author = "Fyodor Dostoevsky"
                )
            }

        } else {

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Reading Activity",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSeafoamGreen
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White
                ) {
                    Text(
                        text = "Your recent reading activity will appear here.",
                        modifier = Modifier.padding(20.dp),
                        fontSize = 14.sp,
                        color = OnSeafoamGreen.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun ProfileStat(
    count: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = OnSeafoamGreen
        )

        Text(
            text = label,
            fontSize = 14.sp,
            color = OnSeafoamGreen
        )
    }
}

@Composable
private fun ProfileTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) OnSeafoamGreen
            else OnSeafoamGreen.copy(alpha = 0.5f),
            modifier = Modifier.padding(vertical = 10.dp)
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (selected) 3.dp else 1.dp)
                .background(
                    if (selected) SeafoamGreenDark
                    else OnSeafoamGreen.copy(alpha = 0.2f)
                )
        )
    }
}

@Composable
private fun BookCover(
    image: Int,
    title: String,
    author: String
) {
    Column(
        modifier = Modifier.width(105.dp)
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = title,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = OnSeafoamGreen,
            maxLines = 1
        )

        Text(
            text = author,
            fontSize = 12.sp,
            color = OnSeafoamGreen.copy(alpha = 0.7f),
            maxLines = 1
        )
    }
}
