package io.github.fakecircle

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Discovery glyphs calibrated against the supplied reference, in a 24-unit coordinate space. */
object DiscoveryIcons {
    val Chat = ImageVector.Builder("ChatRounded",24.dp,24.dp,24f,24f).addPath(
        PathParser().parsePathString("M12 2C5.9 2 1 5.7 1 10.4C1 13.2 2.7 15.6 5.2 17.1L4.3 21.8L9.2 19.2C10.1 19.4 11 19.5 12 19.5C18.1 19.5 23 15.5 23 10.4C23 5.7 18.1 2 12 2Z").toNodes(),
        stroke=SolidColor(Color.Black),strokeLineWidth=1.2f,strokeLineJoin=StrokeJoin.Round).build()
    val ChatFilled = ImageVector.Builder("ChatRoundedFilled",24.dp,24.dp,24f,24f).addPath(
        PathParser().parsePathString("M12 2C5.9 2 1 5.7 1 10.4C1 13.2 2.7 15.6 5.2 17.1L4.3 21.8L9.2 19.2C10.1 19.4 11 19.5 12 19.5C18.1 19.5 23 15.5 23 10.4C23 5.7 18.1 2 12 2Z").toNodes(),fill=SolidColor(Color.Black)).build()
    val PostMenu = ImageVector.Builder("PostMenu",24.dp,24.dp,24f,24f).addPath(
        PathParser().parsePathString("M10 12a2 2 0 1 1 -4 0a2 2 0 1 1 4 0M18 12a2 2 0 1 1 -4 0a2 2 0 1 1 4 0").toNodes(),
        fill=SolidColor(Color.Black)).build()
}

@Composable fun MomentsIcon() {
    val dark=androidx.compose.material3.MaterialTheme.colorScheme.background.luminance()<.5f
    androidx.compose.material3.Icon(if(dark)ReferenceGlyphs.MomentsNight else ReferenceGlyphs.MomentsDay,
        contentDescription=null,modifier=Modifier.size(25.dp),tint=Color.Unspecified)
}
