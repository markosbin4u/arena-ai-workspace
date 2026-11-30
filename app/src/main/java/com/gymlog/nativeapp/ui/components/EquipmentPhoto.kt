package com.gymlog.nativeapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.gymlog.nativeapp.ui.theme.Palette

/**
 * صورة الجهاز: صورة حقيقية إن توفرت، وإلا رسم متجهي.
 * تُستخدم في بطاقات القوائم وشاشة التمرين.
 *
 * @param scrim تعتيم سفلي حتى تُقرأ النصوص فوق الصورة.
 */
@Composable
fun EquipmentPhoto(
    equipmentId: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    scrim: Boolean = false,
) {
    val photo = EquipmentArt.photoFor(equipmentId)

    Box(
        modifier = modifier
            .then(if (photo != null) Modifier.testTag("equipment_photo_$equipmentId") else Modifier)
            .clip(RoundedCornerShape(if (compact) 12.dp else 20.dp))
            .background(Palette.SurfaceSoft),
    ) {
        if (photo != null) {
            Image(
                painter = painterResource(id = photo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            MachineIllustration(
                art = MachineArt.forEquipment(equipmentId),
                modifier = Modifier.fillMaxSize(),
                compact = compact,
            )
        }

        if (scrim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            1f to Palette.BackgroundDeep.copy(alpha = 0.92f),
                        ),
                    ),
            )
        }
    }
}
