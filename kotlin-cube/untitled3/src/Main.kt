import java.awt.*
import javax.swing.*
import kotlin.math.*

data class Vec3(val x: Double, val y: Double, val z: Double)

class Cube3D : JPanel() {
    private val vertices = arrayOf(
        Vec3(-1.0, -1.0, -1.0),
        Vec3(1.0, -1.0, -1.0),
        Vec3(1.0, 1.0, -1.0),
        Vec3(-1.0, 1.0, -1.0),
        Vec3(-1.0, -1.0, 1.0),
        Vec3(1.0, -1.0, 1.0),
        Vec3(1.0, 1.0, 1.0),
        Vec3(-1.0, 1.0, 1.0)
    )

    // Các cạnh nối theo chỉ số vertex
    private val edges = arrayOf(
        Pair(0,1), Pair(1,2), Pair(2,3), Pair(3,0), // mặt sau
        Pair(4,5), Pair(5,6), Pair(6,7), Pair(7,4), // mặt trước
        Pair(0,4), Pair(1,5), Pair(2,6), Pair(3,7)  // các cạnh nối
    )

    // góc xoay
    private var angleX = 0.0
    private var angleY = 0.0
    private var angleZ = 0.0

    init {
        background = Color(30, 30, 30)
        preferredSize = Dimension(640, 640)

        // Timer để animate (60 FPS ~ 16ms)
        Timer(16) {
            angleX += 0.015
            angleY += 0.02
            angleZ += 0.01
            repaint()
        }.start()
    }

    // Hàm xoay 1 điểm quanh trục X
    private fun rotateX(p: Vec3, a: Double): Vec3 {
        val ca = cos(a)
        val sa = sin(a)
        val y = p.y * ca - p.z * sa
        val z = p.y * sa + p.z * ca
        return Vec3(p.x, y, z)
    }

    // Xoay quanh Y
    private fun rotateY(p: Vec3, a: Double): Vec3 {
        val ca = cos(a)
        val sa = sin(a)
        val x = p.x * ca + p.z * sa
        val z = -p.x * sa + p.z * ca
        return Vec3(x, p.y, z)
    }

    // Xoay quanh Z
    private fun rotateZ(p: Vec3, a: Double): Vec3 {
        val ca = cos(a)
        val sa = sin(a)
        val x = p.x * ca - p.y * sa
        val y = p.x * sa + p.y * ca
        return Vec3(x, y, p.z)
    }

    // Chiếu phối cảnh: trả về Point trên màn hình
    private fun project(p: Vec3, width: Int, height: Int): Point {
        // chuyển toạ độ model -> world scale
        val scale = 150.0
        // dịch theo z để tránh chia cho 0 và để "thấy" khối
        val zOffset = 4.0
        val perspective = scale / (p.z + zOffset)
        val x2d = p.x * perspective + width / 2.0
        val y2d = -p.y * perspective + height / 2.0
        return Point(x2d.roundToInt(), y2d.roundToInt())
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g as Graphics2D
        // chất lượng vẽ
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        val w = width
        val h = height

        // Tạo danh sách các đỉnh sau khi xoay
        val transformed = vertices.map { v ->
            var p = v
            p = rotateX(p, angleX)
            p = rotateY(p, angleY)
            p = rotateZ(p, angleZ)
            // có thể scale thêm hoặc dịch z nếu muốn
            p
        }

        // Tính depth trung bình của mỗi cạnh để vẽ thứ tự (simple painter's algorithm)
        val edgeDepths = edges.mapIndexed { idx, e ->
            val depth = (transformed[e.first].z + transformed[e.second].z) / 2.0
            Triple(idx, e, depth)
        }.sortedBy { it.third } // vẽ từ xa -> gần

        // Vẽ mặt dây khung
        g2.stroke = BasicStroke(2.0f)
        for ((_, edge, _) in edgeDepths) {
            val a = transformed[edge.first]
            val b = transformed[edge.second]
            val pa = project(a, w, h)
            val pb = project(b, w, h)

            // màu theo depth (xa nhạt, gần đậm)
            val depthAvg = (a.z + b.z) / 2.0
            val shade = ((1.0 / (1.0 + (depthAvg + 1.0).coerceAtLeast(0.0))) * 200).toInt().coerceIn(60, 220)
            g2.color = Color(shade, shade + 100.coerceAtMost(255 - shade), 255.coerceAtMost(shade)) // chút màu xanh

            g2.drawLine(pa.x, pa.y, pb.x, pb.y)
        }

        // Vẽ điểm các đỉnh (tuỳ chọn)
        g2.color = Color(255, 220, 80)
        for (v in transformed) {
            val p = project(v, w, h)
            g2.fillOval(p.x - 4, p.y - 4, 8, 8)
        }
    }
}

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("3D Cube - Kotlin thuần (wireframe)")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.contentPane.add(Cube3D())
        frame.pack()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}
