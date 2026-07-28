package com.saveit.app.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.saveit.app.data.repository.BudgetRuleStatus
import com.saveit.app.data.repository.CategoryBudgetProgress
import com.saveit.app.ui.theme.Amber700
import com.saveit.app.ui.theme.Emerald700

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    viewModel: InsightsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column {
                            Text(
                                text = "Smart Insights",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "50/30/20 Budget Heuristics & Category Thresholds",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 50/30/20 Rule Breakdown Section
                    uiState.ruleStatus?.let { status ->
                        item {
                            Rule503020Card(status = status)
                        }

                        // Warm Amber Overspending Warning Banner
                        if (status.isNeedsExceeded || status.isWantsExceeded) {
                            item {
                                OverspendingAlertBanner(status = status)
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Category Monthly Caps",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    items(
                        items = uiState.categoryProgressList,
                        key = { it.category }
                    ) { progress ->
                        CategoryProgressRow(
                            progress = progress,
                            onUpdateLimit = { newLimit ->
                                viewModel.updateCategoryLimit(progress.category, newLimit)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Rule503020Card(status: BudgetRuleStatus) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PieChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "50/30/20 Allocation Rule",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Needs 50% Progress
            BudgetRatioBar(
                title = "Needs (50% target — Rent, Bills, Food)",
                actual = status.needsActual,
                target = status.needsTarget,
                barColor = Emerald700
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Wants 30% Progress
            BudgetRatioBar(
                title = "Wants (30% target — Shopping, Entertainment)",
                actual = status.wantsActual,
                target = status.wantsTarget,
                barColor = MaterialTheme.colorScheme.tertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Savings 20% Progress
            BudgetRatioBar(
                title = "Savings & Investments (20% target)",
                actual = status.savingsActual,
                target = status.savingsTarget,
                barColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun BudgetRatioBar(
    title: String,
    actual: Double,
    target: Double,
    barColor: Color
) {
    val progress = if (target > 0) (actual / target).coerceIn(0.0, 1.0).toFloat() else 0f
    val isOver = actual > target

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format("$%.0f / $%.0f", actual, target),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isOver) Amber700 else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (isOver) Amber700 else barColor,
            trackColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun OverspendingAlertBanner(status: BudgetRuleStatus) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Budget warning alert",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Budget Threshold Alert",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = if (status.isNeedsExceeded) {
                        "Your essential 'Needs' spending has passed 50% of monthly income!"
                    } else {
                        "Your discretionary 'Wants' spending has passed 30% of monthly income!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun CategoryProgressRow(
    progress: CategoryBudgetProgress,
    onUpdateLimit: (Double) -> Unit
) {
    val barColor = when {
        progress.isExceeded -> MaterialTheme.colorScheme.error
        progress.isWarning -> Amber700
        else -> Emerald700
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = progress.category,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = String.format("$%.2f / $%.0f", progress.spent, progress.limit),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress.percentSpent.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
