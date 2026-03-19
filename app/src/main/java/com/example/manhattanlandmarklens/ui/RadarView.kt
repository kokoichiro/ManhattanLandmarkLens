package com.example.manhattanlandmarklens.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.manhattanlandmarklens.data.local.entity.BuildingEntity
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarView(
    userHeading: Float,
    nearbyBuildings: List<BuildingEntity>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(Color(0x80000000))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = center
            val radius = size.minDimension / 2
            
            // Draw user
            drawCircle(Color.White, radius = 4.dp.toPx(), center = center)
            
            // Draw FOV cone based on userHeading (simplified)
            // ...
            
            // Draw buildings relative to user
            // This requires calculating relative position from Lat/Lng which is complex here without user location passed in.
            // For prototype, we will just place random dots or skip accurate placement if user location is missing.
            // Assuming nearbyBuildings are relative to user for this view context...
            // Let's just draw dots for now if we don't have relative coords calculated.
        }
    }
}
