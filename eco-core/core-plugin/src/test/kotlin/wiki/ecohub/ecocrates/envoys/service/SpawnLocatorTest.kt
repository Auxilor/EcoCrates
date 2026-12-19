package wiki.ecohub.ecocrates.envoys.service

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpawnLocatorTest {
    @Test
    fun `shell offsets nearest first`() {
        for (radius in 1..4) {
            val distances = SpawnLocator.shellOffsets(radius).map { (x, y, z) -> x * x + y * y + z * z }
            assertEquals(expected = distances.sorted(), actual = distances, message = "radius $radius")
        }
    }

    @Test
    fun `shell offsets cover surface`() {
        for (radius in 1..4) {
            val offsets = SpawnLocator.shellOffsets(radius)
            val side = 2 * radius + 1
            val inner = 2 * radius - 1

            assertEquals(expected = side * side * side - inner * inner * inner, actual = offsets.toSet().size)
            assertTrue(offsets.all { (x, y, z) -> maxOf(a = abs(x), b = abs(y), c = abs(z)) == radius })
        }
    }
}
