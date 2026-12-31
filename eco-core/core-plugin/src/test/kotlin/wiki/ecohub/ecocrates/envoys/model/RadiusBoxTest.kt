package wiki.ecohub.ecocrates.envoys.model

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RadiusBoxTest {
    @Test
    fun `zero radius rolls centre`() {
        val box = RadiusBox("world", BlockPos(x = 10, y = 64, z = -20), 0, 0, 0)
        repeat(20) {
            assertEquals(expected = BlockPos(x = 10, y = 64, z = -20), actual = box.roll())
        }
    }

    @Test
    fun `rolls stay inside box`() {
        val box = RadiusBox(
            worldName = "world",
            center = BlockPos(x = 0, y = 70, z = 0),
            xRadius = 8,
            yRadius = 3,
            zRadius = 16
        )
        val random = Random(99)

        repeat(2000) {
            val pos = box.roll(random)
            assertTrue(pos.x in -8..8, "x was ${pos.x}")
            assertTrue(pos.y in 67..73, "y was ${pos.y}")
            assertTrue(pos.z in -16..16, "z was ${pos.z}")
        }
    }

    @Test
    fun `negative radii become zero`() {
        val box = RadiusBox("world", BlockPos(5, 5, 5), -4, -4, -4)
        repeat(20) {
            assertEquals(expected = BlockPos(5, 5, 5), actual = box.roll())
        }
    }

    @Test
    fun `rolls cover full range`() {
        val box = RadiusBox(worldName = "world", center = BlockPos(0, 0, 0), xRadius = 2, yRadius = 0, zRadius = 0)
        val seen = mutableSetOf<Int>()
        val random = Random(7)

        repeat(500) { seen.add(box.roll(random).x) }

        assertEquals(expected = setOf(-2, -1, 0, 1, 2), actual = seen)
    }
}
