package com.chuprovatata.watchlistapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chuprovatata.watchlistapp.R

@Composable
fun RatingBar(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (i in 1..5) {
            Icon(
                painter = if (i <= rating)
                    painterResource(id = R.drawable.popcorn)
                else
                    painterResource(id = R.drawable.popcorn_uncolored),
                contentDescription = "Rating $i",
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(40.dp)
                    .clickable(enabled = enabled) {
                        onRatingChanged(i)
                    }
            )
        }
    }
}

@Preview
@Composable
fun RatingBarPreview() {
    RatingBar(rating = 3, onRatingChanged = {})
}