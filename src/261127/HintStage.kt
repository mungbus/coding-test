package `261127`

class HintStage {
    fun solution(cost: Array<IntArray>, hint: Array<IntArray>): Int {
        val n = cost.size

        // 각 스테이지(0-based)별로 현재 보유 중인 힌트권 개수
        // 조합마다 배열을 복사하지 않고 1개를 공유한 뒤, 백트래킹으로 원복하며 재사용
        val hintCounts = IntArray(n)

        // 지금까지 발견한 전체 최소 비용
        var minCost = Int.MAX_VALUE

        /**
         * @param stage   현재 진행 중인 스테이지 인덱스 (0 ~ n-1, 실제 번호는 stage + 1)
         * @param accCost 이전 스테이지(0 ~ stage-1)까지 누적된 [해결 비용 + 번들 구매 비용]
         */
        fun dfs(stage: Int, accCost: Int) {
            // [그리디 적용]
            // - i번 힌트권은 오직 i번 스테이지에서만 쓸 수 있고, 많이 쓸수록 무조건 저렴해짐
            // - 따라서 보유한 힌트권은 아끼지 않고 전부 사용하는 것이 항상 최적
            // - 단, 번들에 같은 번호가 중복 포함되어 n-1장을 초과할 수 있으므로 최대 한도(n-1)로 제한
            val usableHints = minOf(hintCounts[stage], n - 1)

            // 이전 스테이지들의 번들 선택이 끝난 시점이므로, 현재 스테이지 해결 비용을 바로 확정 가능
            val currentCost = accCost + cost[stage][usableHints]

            // [가지치기 1]
            // 이후 발생할 모든 해결 비용과 번들 비용은 0 이상이므로,
            // 현재 누적 비용이 이미 찾은 최소 비용 이상이면 더 내려가도 갱신 불가능
            if (currentCost >= minCost) return

            // [종료 조건]
            // 마지막 스테이지(n-1)는 판매하는 번들이 없으므로 여기서 최소 비용을 갱신하고 종료
            // (위 가지치기를 통과했으므로 currentCost < minCost가 보장됨)
            if (stage == n - 1) {
                minCost = currentCost
                return
            }

            // 현재 스테이지에서 살 수 있는 힌트 번들 정보
            // bundle[0]: 번들 가격, bundle[1..끝]: 들어있는 힌트권 번호(1-based)
            val bundle = hint[stage]

            // [분기 1] 현재 스테이지 번들을 구매하지 않고 다음 스테이지로 이동
            // - 번들 가격이 0원이라면 안 살 이유가 전혀 없으므로(무조건 이득),
            //   유료 번들(> 0)일 때만 '미구매' 분기를 탐색하여 불필요한 탐색 제거
            if (bundle[0] > 0) {
                dfs(stage + 1, currentCost)
            }

            // [분기 2] 현재 스테이지 번들을 구매하고 다음 스테이지로 이동
            val nextCost = currentCost + bundle[0]

            // [가지치기 2] 번들 가격을 더한 시점에 이미 minCost 이상이면 하위 탐색 생략
            if (nextCost < minCost) {
                // 번들에 포함된 힌트권 반영 (문제의 스테이지 번호는 1-based이므로 -1 해서 인덱스 변환)
                for (i in 1 until bundle.size) {
                    hintCounts[bundle[i] - 1]++
                }

                // 힌트권을 반영한 상태로 다음 스테이지 탐색
                dfs(stage + 1, nextCost)

                // [백트래킹 원복]
                // 이 분기 탐색이 끝났으므로 다른 조합에 영향을 주지 않도록 증가시켰던 힌트권 회수
                for (i in 1 until bundle.size) {
                    hintCounts[bundle[i] - 1]--
                }
            }
        }

        // 0번 스테이지(실제 1번), 누적 비용 0원에서 완전 탐색 시작
        dfs(0, 0)
        return minCost
    }
}

fun main() {
    data class TestCase(
        val cost: Array<IntArray>,
        val hint: Array<IntArray>,
        val expected: Int
    )

    val testCases = listOf(
        // 입출력 예 #1
        TestCase(
            cost = arrayOf(
                intArrayOf(160, 140, 120, 110, 60),
                intArrayOf(290, 270, 260, 120, 10),
                intArrayOf(160, 130, 120, 60, 20),
                intArrayOf(160, 120, 80, 70, 20),
                intArrayOf(110, 70, 60, 30, 20)
            ),
            hint = arrayOf(
                intArrayOf(40, 2, 3),
                intArrayOf(40, 5, 3),
                intArrayOf(20, 5, 4),
                intArrayOf(50, 5, 5)
            ),
            expected = 810
        ),
        // 입출력 예 #2
        TestCase(
            cost = arrayOf(
                intArrayOf(110, 100, 90, 80, 70, 50, 10),
                intArrayOf(170, 160, 150, 140, 130, 110, 30),
                intArrayOf(260, 250, 190, 180, 170, 130, 100),
                intArrayOf(170, 150, 120, 90, 60, 40, 30),
                intArrayOf(220, 140, 110, 100, 70, 60, 50),
                intArrayOf(290, 180, 150, 130, 100, 20, 10),
                intArrayOf(110, 100, 90, 70, 50, 40, 30)
            ),
            hint = arrayOf(
                intArrayOf(40, 3, 4, 3),
                intArrayOf(80, 3, 7, 4),
                intArrayOf(40, 7, 6, 5),
                intArrayOf(40, 7, 5, 5),
                intArrayOf(50, 6, 7, 6),
                intArrayOf(30, 7, 7, 7)
            ),
            expected = 1080
        ),
        // 입출력 예 #3
        TestCase(
            cost = arrayOf(
                intArrayOf(290, 270, 170, 100, 60, 20),
                intArrayOf(210, 190, 180, 170, 120, 80),
                intArrayOf(200, 180, 170, 80, 40, 20),
                intArrayOf(100, 90, 70, 60, 40, 10),
                intArrayOf(230, 200, 170, 150, 90, 80),
                intArrayOf(150, 100, 80, 60, 40, 10)
            ),
            hint = arrayOf(
                intArrayOf(230, 2, 2, 2, 2),
                intArrayOf(330, 5, 3, 4, 3),
                intArrayOf(180, 5, 4, 4, 6),
                intArrayOf(280, 5, 5, 6, 6),
                intArrayOf(260, 6, 6, 6, 6)
            ),
            expected = 1180
        ),
        // 입출력 예 #4 (무료 번들 케이스)
        TestCase(
            cost = arrayOf(
                intArrayOf(49250, 42271, 40724, 36310, 32560, 30670, 24100, 10378),
                intArrayOf(58510, 56101, 54078, 32864, 31443, 19451, 18098, 7187),
                intArrayOf(68812, 66112, 65024, 60529, 53992, 39865, 31325, 17700),
                intArrayOf(13768, 12866, 11379, 10425, 6853, 6176, 5655, 2556),
                intArrayOf(51748, 48647, 41478, 39756, 25302, 18081, 16504, 811),
                intArrayOf(52690, 34113, 32370, 29555, 19343, 11763, 7566, 5962),
                intArrayOf(9306, 9190, 8196, 7573, 6275, 4723, 1316, 212),
                intArrayOf(40713, 40158, 31449, 22349, 20956, 20377, 19489, 14450)
            ),
            hint = arrayOf(
                intArrayOf(0, 2, 4, 6, 2),
                intArrayOf(0, 6, 3, 3, 4),
                intArrayOf(0, 6, 4, 5, 5),
                intArrayOf(0, 7, 5, 8, 7),
                intArrayOf(0, 7, 7, 7, 7),
                intArrayOf(0, 7, 7, 7, 8),
                intArrayOf(0, 8, 8, 8, 8)
            ),
            expected = 267789
        ),
        // 입출력 예 #5
        TestCase(
            cost = arrayOf(
                intArrayOf(330, 300, 277, 162, 126),
                intArrayOf(640, 392, 358, 345, 231),
                intArrayOf(960, 872, 678, 392, 113),
                intArrayOf(210, 195, 176, 42, 37),
                intArrayOf(980, 964, 623, 327, 154)
            ),
            hint = arrayOf(
                intArrayOf(976, 2, 2, 3, 5, 3, 3),
                intArrayOf(746, 3, 3, 3, 3, 4, 3),
                intArrayOf(319, 5, 4, 4, 4, 4, 4),
                intArrayOf(966, 5, 5, 5, 5, 5, 5)
            ),
            expected = 3004
        ),
        // 입출력 예 #6
        TestCase(
            cost = arrayOf(
                intArrayOf(230, 223, 192, 93, 59, 33),
                intArrayOf(290, 240, 193, 117, 113, 42),
                intArrayOf(950, 908, 796, 598, 574, 328),
                intArrayOf(720, 692, 588, 237, 102, 61),
                intArrayOf(780, 569, 522, 450, 337, 293),
                intArrayOf(850, 837, 768, 568, 382, 124)
            ),
            hint = arrayOf(
                intArrayOf(158, 2, 2, 3),
                intArrayOf(260, 5, 4, 3),
                intArrayOf(268, 4, 4, 4),
                intArrayOf(426, 5, 5, 6),
                intArrayOf(330, 6, 6, 6)
            ),
            expected = 3426
        )
    )

    val solver = HintStage()
    testCases.forEachIndexed { idx, tc ->
        val start = System.nanoTime()
        val actual = solver.solution(tc.cost, tc.hint)
        val elapsedMs = (System.nanoTime() - start) / 1_000_000.0
        val status = if (actual == tc.expected) "PASS" else "FAIL"
        println("Case #${idx + 1}: [$status] result=$actual, expected=${tc.expected} (${"%.3f".format(elapsedMs)}ms)")
    }
}
