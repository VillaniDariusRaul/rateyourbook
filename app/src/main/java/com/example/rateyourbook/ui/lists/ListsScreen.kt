
package com.example.rateyourbook.ui.lists

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rateyourbook.R
import com.example.rateyourbook.ui.theme.BackgroundPink
import com.example.rateyourbook.ui.theme.SeafoamGreenDark
import com.example.rateyourbook.ui.theme.SeafoamGreen
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Book

@Composable
fun ListsScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPink)
            .padding(horizontal = 20.dp, vertical = 40.dp)
    ) {
        Text(
            text = "My Books",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            color = SeafoamGreenDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        Spacer(
            modifier = Modifier
                .width(55.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SeafoamGreen)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Your personal reading collection",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            shape = RoundedCornerShape(12.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = SeafoamGreenDark
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = "Create New List",
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        ListCard(
            name = "Want to Read",
            count = 3,
            books = listOf(
                R.drawable.book_dune,
                R.drawable.book_1984,
                R.drawable.book_demons
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        ListCard(
            name = "Currently Reading",
            count = 1,
            books = listOf(
                R.drawable.book_1984
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        ListCard(
            name = "Read",
            count = 3,
            books = listOf(
                R.drawable.book_demons,
                R.drawable.book_dune,
                R.drawable.book_1984
            )
        )
    }
}

@Composable
fun ListCard(
    name: String,
    count: Int,
    books: List<Int>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SeafoamGreenDark
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "$count books",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                books.take(3).forEach { book ->
                    Image(
                        painter = painterResource(id = book),
                        contentDescription = null,
                        modifier = Modifier
                            .size(width = 48.dp, height = 68.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }
        }
    }
}
