package com.example.personalfinancecompanionmobileapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChallengeCard(
    challenge: com.example.personalfinancecompanionmobileapp.data.database.SavingsChallenge,
    progress: Float,
    daysRemaining: Int,
    onProgress: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val progressAnimation by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        )
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChallengeIcon(
                            challengeType = challenge.challengeType,
                            difficulty = challenge.difficulty,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = challenge.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = challenge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Progress Ring
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ProgressRing(
                            progress = progressAnimation,
                            modifier = Modifier.size(80.dp),
                            strokeWidth = 8.dp,
                            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                            progressColor = getProgressColor(progress, challenge.difficulty)
                        )
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (daysRemaining > 0) {
                                Text(
                                    text = "${daysRemaining}d left",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                Column {
                    IconButton(
                        onClick = { expanded = !expanded }
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More options"
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Bar
            LinearProgressIndicator(
                progress = { progressAnimation },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = getProgressColor(progress, challenge.difficulty)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Amount Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Current: ${formatCurrency(challenge.currentAmount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Target: ${formatCurrency(challenge.targetAmount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Streak indicator for applicable challenges
            if (challenge.streakDays > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFF6B35),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${challenge.streakDays} day streak!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF6B35)
                    )
                }
            }
            
            // Action Buttons
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onProgress,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Update")
                }
                
                if (progress >= 1.0f) {
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Complete")
                    }
                }
            }
        }
        
        // Dropdown Menu
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("View Details") },
                onClick = {
                    expanded = false
                    onProgress()
                },
                leadingIcon = {
                    Icon(Icons.Default.Info, contentDescription = null)
                }
            )
            DropdownMenuItem(
                text = { Text("Delete Challenge") },
                onClick = {
                    expanded = false
                    onDelete()
                },
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null)
                }
            )
        }
    }
}

@Composable
internal fun ChallengeIcon(
    challengeType: com.example.personalfinancecompanionmobileapp.data.database.ChallengeType,
    difficulty: com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty,
    modifier: Modifier = Modifier
) {
    val (icon, color) = when (challengeType) {
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeType.MONTHLY_SAVINGS -> 
            Icons.Default.Savings to Color(0xFF4CAF50)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeType.NO_SPEND_DAYS -> 
            Icons.Default.Block to Color(0xFFF44336)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeType.CATEGORY_LIMIT -> 
            Icons.Default.Category to Color(0xFFFF9800)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeType.DAILY_SAVINGS -> 
            Icons.Default.Today to Color(0xFF2196F3)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeType.PERCENTAGE_SAVINGS -> 
            Icons.Default.Percent to Color(0xFF9C27B0)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeType.MILESTONE_CHALLENGE -> 
            Icons.Default.Flag to Color(0xFF795548)
    }
    
    val backgroundColor = when (difficulty) {
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.EASY -> Color(0xFFE8F5E8)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.MEDIUM -> Color(0xFFFFF3E0)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.HARD -> Color(0xFFFFE0E0)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.EXTREME -> Color(0xFFE0E0E0)
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val center = Offset(canvasWidth / 2, canvasHeight / 2)
        val radius = (minOf(canvasWidth, canvasHeight) / 2) - strokeWidth.toPx() / 2
        
        // Background circle
        drawCircle(
            color = backgroundColor,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth.toPx())
        )
        
        // Progress arc
        drawArc(
            color = progressColor,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            size = Size(radius * 2, radius * 2),
            topLeft = Offset(center.x - radius, center.y - radius),
            style = Stroke(width = strokeWidth.toPx())
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeCreationCard(
    title: String,
    description: String,
    icon: ImageVector,
    difficulty: com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (difficulty) {
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.EASY -> Color(0xFFE8F5E8)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.MEDIUM -> Color(0xFFFFF3E0)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.HARD -> Color(0xFFFFE0E0)
        com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty.EXTREME -> Color(0xFFE0E0E0)
    }
    
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChallengeStatsCard(
    activeChallenges: Int,
    completedChallenges: Int,
    totalSavings: BigDecimal,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "🏆 Challenge Stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeChallenges.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = completedChallenges.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Text(
                        text = "Completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatCurrency(totalSavings),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2196F3)
                    )
                    Text(
                        text = "Saved",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun getProgressColor(
    progress: Float, 
    difficulty: com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty
): Color {
    return when {
        progress >= 1.0f -> Color(0xFF4CAF50)
        progress >= 0.75f -> Color(0xFF8BC34A)
        progress >= 0.5f -> Color(0xFFFF9800)
        progress >= 0.25f -> Color(0xFFFF5722)
        else -> Color(0xFFF44336)
    }
}

private fun formatCurrency(amount: BigDecimal): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}
