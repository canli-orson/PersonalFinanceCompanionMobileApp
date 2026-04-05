package com.example.personalfinancecompanionmobileapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.math.BigDecimal

@Composable
fun InsightsOverviewCard(
    totalIncome: BigDecimal,
    totalExpenses: BigDecimal,
    netSavings: BigDecimal,
    averageDailySpending: BigDecimal,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "📊 Financial Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FinancialMetric(
                    label = "Income",
                    amount = totalIncome,
                    color = Color(0xFF4CAF50),
                    icon = Icons.Default.TrendingUp
                )
                
                FinancialMetric(
                    label = "Expenses",
                    amount = totalExpenses,
                    color = Color(0xFFF44336),
                    icon = Icons.Default.TrendingDown
                )
                
                FinancialMetric(
                    label = "Savings",
                    amount = netSavings,
                    color = if (netSavings >= BigDecimal.ZERO) Color(0xFF4CAF50) else Color(0xFFF44336),
                    icon = Icons.Default.Savings
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Divider()
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Average",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCurrency(averageDailySpending),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FinancialMetric(
    label: String,
    amount: BigDecimal,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatCurrency(amount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun WeeklyComparisonCard(
    comparison: com.example.personalfinancecompanionmobileapp.ui.insights.WeeklyComparison,
    modifier: Modifier = Modifier
) {
    val changeColor = when {
        comparison.changePercentage > 10 -> Color(0xFFF44336) // Red for significant increase
        comparison.changePercentage > 0 -> Color(0xFFFF9800) // Orange for moderate increase
        comparison.changePercentage < -10 -> Color(0xFF4CAF50) // Green for significant decrease
        comparison.changePercentage < 0 -> Color(0xFF2196F3) // Blue for moderate decrease
        else -> MaterialTheme.colorScheme.onSurface // Neutral
    }
    
    val changeIcon = when {
        comparison.changePercentage > 0 -> Icons.Default.TrendingUp
        comparison.changePercentage < 0 -> Icons.Default.TrendingDown
        else -> Icons.Default.TrendingFlat
    }
    
    val changeText = when {
        comparison.changePercentage > 0 -> "+${String.format("%.1f", comparison.changePercentage)}%"
        comparison.changePercentage < 0 -> "${String.format("%.1f", comparison.changePercentage)}%"
        else -> "No change"
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📈 Weekly Comparison",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "This Week",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCurrency(comparison.thisWeekExpenses),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Last Week",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCurrency(comparison.lastWeekExpenses),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = changeIcon,
                    contentDescription = null,
                    tint = changeColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = changeText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = changeColor
                )
                Text(
                    text = " vs last week",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryBreakdownCard(
    categories: List<com.example.personalfinancecompanionmobileapp.ui.insights.CategorySpending>,
    highestSpendingCategory: com.example.personalfinancecompanionmobileapp.ui.insights.CategorySpending?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏷️ Category Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Highest spending category highlight
            highestSpendingCategory?.let { category ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF3E0))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Highest Spending",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9800)
                            )
                            Text(
                                text = "${category.name}: ${formatCurrency(category.amount)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Top categories list
            categories.forEach { category ->
                CategorySpendingItem(
                    name = category.name,
                    amount = category.amount,
                    percentage = category.percentage,
                    color = category.color
                )
                
                if (categories.last() != category) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun CategorySpendingItem(
    name: String,
    amount: BigDecimal,
    percentage: Float,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${String.format("%.1f", percentage)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Text(
            text = formatCurrency(amount),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun MonthlyTrendChart(
    data: List<com.example.personalfinancecompanionmobileapp.ui.insights.MonthlyDataPoint>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "📈 Monthly Trend",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                LineChart(
                    data = data,
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem(
                    color = Color(0xFF4CAF50),
                    label = "Income"
                )
                LegendItem(
                    color = Color(0xFFF44336),
                    label = "Expenses"
                )
                LegendItem(
                    color = Color(0xFF2196F3),
                    label = "Savings"
                )
            }
        }
    }
}

@Composable
private fun LineChart(
    data: List<com.example.personalfinancecompanionmobileapp.ui.insights.MonthlyDataPoint>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val padding = 40f
        val chartWidth = canvasWidth - padding * 2
        val chartHeight = canvasHeight - padding * 2
        
        if (data.isNotEmpty()) {
            val maxValue = maxOf(
                data.maxOfOrNull { it.income.toFloat() } ?: 0f,
                data.maxOfOrNull { it.expenses.toFloat() } ?: 0f,
                data.maxOfOrNull { it.savings.toFloat() } ?: 0f
            )
            
            if (maxValue > 0) {
                val xStep = chartWidth / (data.size - 1)
                
                // Draw grid lines
                for (i in 0..4) {
                    val y = padding + (chartHeight / 4) * i
                    drawLine(
                        start = Offset(padding, y),
                        end = Offset(canvasWidth - padding, y),
                        color = Color.LightGray.copy(alpha = 0.3f),
                        strokeWidth = 1f
                    )
                }
                
                // Draw income line
                val incomePath = androidx.compose.ui.graphics.Path().apply {
                    data.forEachIndexed { index, point ->
                        val x = padding + index * xStep
                        val y = padding + chartHeight - (point.income.toFloat() / maxValue) * chartHeight
                        if (index == 0) {
                            moveTo(x, y)
                        } else {
                            lineTo(x, y)
                        }
                    }
                }
                drawPath(
                    path = incomePath,
                    color = Color(0xFF4CAF50),
                    style = Stroke(width = 3f)
                )
                
                // Draw expenses line
                val expensesPath = androidx.compose.ui.graphics.Path().apply {
                    data.forEachIndexed { index, point ->
                        val x = padding + index * xStep
                        val y = padding + chartHeight - (point.expenses.toFloat() / maxValue) * chartHeight
                        if (index == 0) {
                            moveTo(x, y)
                        } else {
                            lineTo(x, y)
                        }
                    }
                }
                drawPath(
                    path = expensesPath,
                    color = Color(0xFFF44336),
                    style = Stroke(width = 3f)
                )
                
                // Draw month labels
                data.forEachIndexed { index, point ->
                    val x = padding + index * xStep
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.BLACK
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        drawText(
                            point.month,
                            x,
                            canvasHeight - 10f,
                            paint
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun TransactionPatternsCard(
    patterns: com.example.personalfinancecompanionmobileapp.ui.insights.TransactionPatterns,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "🔍 Transaction Patterns",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Most frequent patterns
            patterns.mostFrequentIncomeCategory?.let { pattern ->
                PatternItem(
                    icon = Icons.Default.TrendingUp,
                    title = "Most Common Income",
                    description = pattern.description,
                    value = pattern.value
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            patterns.mostFrequentExpenseCategory?.let { pattern ->
                PatternItem(
                    icon = Icons.Default.TrendingDown,
                    title = "Most Common Expense",
                    description = pattern.description,
                    value = pattern.value
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Financial insights
            if (patterns.averageExpenseAmount > BigDecimal.ZERO) {
                PatternItem(
                    icon = Icons.Default.Calculate,
                    title = "Average Expense",
                    description = "Per transaction",
                    value = formatCurrency(patterns.averageExpenseAmount)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            patterns.largestExpense?.let { expense ->
                PatternItem(
                    icon = Icons.Default.PriorityHigh,
                    title = "Largest Expense",
                    description = expense.description,
                    value = formatCurrency(expense.amount)
                )
            }
        }
    }
}

@Composable
private fun PatternItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End
        )
    }
}

private fun formatCurrency(amount: BigDecimal): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US)
    return formatter.format(amount)
}
