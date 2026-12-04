package `261205`

import java.util.Collections
import java.util.PriorityQueue

class FindMedianFromDataStream {
    // 작은 절반을 담는 Max Heap
    private val small = PriorityQueue<Int>(Collections.reverseOrder())

    // 큰 절반을 담는 Min Heap
    private val large = PriorityQueue<Int>()

    fun addNum(num: Int) {
        small.offer(num)
        large.offer(small.poll())

        if (large.size > small.size) {
            small.offer(large.poll())
        }
    }

    fun findMedian(): Double {
        return if (small.size > large.size) {
            small.peek().toDouble()
        } else {
            (small.peek() + large.peek()) / 2.0
        }
    }
}
