// Glory be to the name of the LORD GOD
package com.den.steward.backend.states

import androidx.compose.runtime.Stable
import com.developerstring.jetco.ui.charts.linegraph.model.LineGraphSeries
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Stable
data class LineChartDataCollection(
    val xAxisLabels: ImmutableList<String> = persistentListOf(),
    val lineGraphSeries: ImmutableList<LineGraphSeries> = persistentListOf()
)
