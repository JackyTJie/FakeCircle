package io.github.fakecircle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import kotlin.math.*

/** Independently drawn thin outline icons matching the reference's visual weight. */
object WeIcons {
    private fun outline(name: String, path: String) = ImageVector.Builder(name,24.dp,24.dp,24f,24f).addPath(
        PathParser().parsePathString(path).toNodes(),stroke=SolidColor(Color.Black),strokeLineWidth=1.25f,strokeLineCap=StrokeCap.Round,strokeLineJoin=StrokeJoin.Round).build()
    val Back=outline("Back","M15 3L6 12L15 21")
    val Search=outline("Search","M10.5 2.5a8 8 0 1 0 0 16a8 8 0 1 0 0 -16M16.5 16.5L22 22")
    val Add=outline("Add","M12 1a11 11 0 1 0 0 22a11 11 0 1 0 0 -22M12 5V19M5 12H19")
    val Camera=outline("Camera","M2 7H7L9 3H15L17 7H22V21H2ZM12 9a4 4 0 1 0 0 8a4 4 0 1 0 0 -8")
    val Chat=outline("Chat","M12 2C6 2 1 5.5 1 10.5C1 13.5 2.5 15.5 5 17L4 22L9 19C16 21 23 16.5 23 10.5C23 5.5 18 2 12 2Z")
    val Person=outline("Person","M12 1C9.5 1 8 3 8 6C8 9 10 10 9 12C8 14 3 16 2 18V22H22V18C21 16 16 14 15 12C14 10 16 9 16 6C16 3 14.5 1 12 1Z")
    val Contacts=outline("Contacts","M10 1C7.5 1 6 3 6 6C6 9 8 10 7 12C6 14 2 16 1 18V22H20V18C19 16 14 14 13 12C12 10 14 9 14 6C14 3 12.5 1 10 1ZM18 6H23M18 10H23M19 14H23")
    val Discover=ImageVector.Builder("Discover",24.dp,24.dp,24f,24f).addPath(PathParser().parsePathString("M12 0a12 12 0 1 0 0 24a12 12 0 1 0 0 -24M8 9L18 5L14 15L4 19Z").toNodes(),fill=SolidColor(Color.Black),pathFillType=PathFillType.EvenOdd).build()
    val Mini=outline("MiniProgram","M12 1a11 11 0 1 0 0 22a11 11 0 1 0 0 -22M11 11V7C11 3 18 4 18 8C18 11 14 12 13 13V17C13 21 6 20 6 16C6 13 10 12 11 11Z")
    val Scan=outline("Scan","M7 2H3V7M17 2H21V7M3 17V22H7M21 17V22H17M5 12H19M6 8V16M18 8V16")
    val Look=outline("Look","M12 1L21 6V18L12 23L3 18V6ZM3 6L12 11L21 6M12 11V23M3 18L12 13L21 18M12 1V11")
    val Spark=outline("Spark","M12 1L11 8M3 6L8 9M1 13L8 12M5 22L9 15M16 22L13 15M23 11L16 11")
}
@Composable fun MomentsIcon() {
    val colors=listOf(Color(0xFF6397CC),Color(0xFF8B79C7),Color(0xFFD7776B),Color(0xFFC5A759),Color(0xFF8DB36C),Color(0xFF5BAD85))
    Canvas(Modifier.size(25.dp)) {
        val radius=size.minDimension*.44f; val center=Offset(size.width/2,size.height/2);val stroke=size.width*.045f
        colors.forEachIndexed {i,c ->
            drawArc(c,startAngle=i*60f-90,sweepAngle=60f,useCenter=false,topLeft=Offset(center.x-radius,center.y-radius),size=androidx.compose.ui.geometry.Size(radius*2,radius*2),style=Stroke(stroke))
            val angle=(i*60-90)*PI/180
            val from=Offset(center.x+radius*cos(angle).toFloat(),center.y+radius*sin(angle).toFloat())
            val to=Offset(center.x+radius*.48f*cos(angle+PI*.67).toFloat(),center.y+radius*.48f*sin(angle+PI*.67).toFloat())
            drawLine(c,from,to,strokeWidth=stroke)
        }
    }
}
