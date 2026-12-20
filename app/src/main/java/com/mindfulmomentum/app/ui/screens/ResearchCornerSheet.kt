package com.mindfulmomentum.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.EvidenceLevel
import com.mindfulmomentum.app.data.local.ResearchArticle
import com.mindfulmomentum.app.data.local.ResearchCatalog
import com.mindfulmomentum.app.ui.components.CalmCard
import com.mindfulmomentum.app.ui.components.EvidenceBadgePill
import com.mindfulmomentum.app.ui.theme.MindfulTheme

@Composable
fun ResearchCornerScreen(onClose: () -> Unit) {
    val c = MindfulTheme.colors
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") ResearchCatalog.articles
        else ResearchCatalog.articles.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Research Corner", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                Text(
                    "Bundled offline · Always free · Clear evidence labels",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = c.textPrimary)
            }
        }

        // Compact legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ResearchCatalog.categories.forEach { cat ->
                val active = cat == selectedCategory
                Text(
                    text = cat,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) c.onSage else c.textSecondary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) c.sage else c.surfaceMuted)
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CalmCard(containerColor = c.surface) {
                    Text(
                        "How to read the badges",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    EvidenceLevel.entries.forEach { level ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            EvidenceBadgePill(level = level)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = level.definition,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { article ->
                ResearchArticleCard(
                    article = article,
                    expanded = expandedId == article.id,
                    onToggle = { expandedId = if (expandedId == article.id) null else article.id }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ResearchArticleCard(
    article: ResearchArticle,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val c = MindfulTheme.colors
    CalmCard(modifier = Modifier.clickable(onClick = onToggle)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EvidenceBadgePill(level = article.evidenceLevel)
            Text(
                text = article.category,
                style = MaterialTheme.typography.labelMedium,
                color = c.textTertiary
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(article.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
        Spacer(Modifier.height(4.dp))
        Text(article.citationMeta, style = MaterialTheme.typography.bodyMedium, color = c.textTertiary)
        Spacer(Modifier.height(8.dp))
        Text(article.summary, style = MaterialTheme.typography.bodyLarge, color = c.textPrimary)

        if (expanded) {
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = c.surfaceMuted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "What remains uncertain",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        article.uncertainty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = c.sageSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "What this means in Mindful Momentum",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.sage
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        article.appImplication,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textPrimary
                    )
                }
            }
            if (article.showEpigeneticsFooter) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = c.starSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "DNA and epigenetics research is included purely for learning. Mindful Momentum never uses biological claims to label you, set goals, or restrict apps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tap to read limits & app takeaway",
                style = MaterialTheme.typography.labelMedium,
                color = c.sage
            )
        }
    }
}
