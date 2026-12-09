package com.gymflow.app.presentation.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.data.database.entity.Equipment
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SelectionCard
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun AvailableEquipmentStep(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val selectedEquipment by viewModel.availableEquipment.collectAsStateWithLifecycle()

    val equipmentList = listOf(
        Equipment.DUMBBELL to androidx.compose.material.icons.Icons.Default.SportsGymnastics,
        Equipment.BARBELL to androidx.compose.material.icons.Icons.Default.FitnessCenter,
        Equipment.CABLE to androidx.compose.material.icons.Icons.Default.Cable,
        Equipment.MACHINE to androidx.compose.material.icons.Icons.Default.PrecisionManufacturing,
        Equipment.BODYWEIGHT to androidx.compose.material.icons.Icons.Default.AccessibilityNew,
        Equipment.RESISTANCE_BAND to androidx.compose.material.icons.Icons.Default.RemoveRedEye,
        Equipment.KETTLEBELL to androidx.compose.material.icons.Icons.Default.Pool,
        Equipment.NONE to androidx.compose.material.icons.Icons.Default.Block
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontals,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Hangi ekipmanlara erişimin var?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Ekipmanlarına uygun hareketleri programa ekleyeceğiz. Birden fazla seçebilirsin.",
            fontSize = 16.sp,
            color = GymFlowTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(equipmentList) { (equipment, icon) ->
                val isSelected = equipment in selectedEquipment
                SelectionCard(
                    isSelected = isSelected,
                    onClick = { viewModel.toggleEquipment(equipment) }
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) GymFlowTheme.colorScheme.onPrimary else GymFlowTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isSelected) GymFlowTheme.colorScheme.primary else GymFlowTheme.colorScheme.primaryContainer,
                                        androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                                    )
                                    .padding(8.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = equipment.displayNameTr,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = GymFlowTheme.colorScheme.onSurface
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                contentDescription = "Seçili",
                                tint = GymFlowTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedEquipment.isEmpty()) {
            Text(
                text = "En az bir ekipman seçmelisin",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.error,
                fontWeight = FontWeight.Medium
            )
        }
    }
}