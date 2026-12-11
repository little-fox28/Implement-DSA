package Leetcode.medium.LongestSubstring;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Senior Java Tester & Senior Developer Test Suite for LeetCode #3:
 * Longest Substring Without Repeating Characters.
 *
 * Test Design Methodology:
 * 1. Equivalence Partitioning (EP):
 *    - EP-1: Typical strings with repeating characters ("abcabcbb", "pwwkew").
 *    - EP-2: All identical characters ("bbbbb", "   ").
 *    - EP-3: All unique characters ("abcdefg", special ASCII symbols).
 *    - EP-4: Mixed character sets (uppercase/lowercase, digits, symbols, spaces).
 *
 * 2. Boundary Value Analysis (BVA):
 *    - String length constraints (0 <= s.length <= 5 * 10^4):
 *      * Minimum length: 0 ("" -> 0).
 *      * Single character: length 1 ("a" -> 1, " " -> 1).
 *      * Two characters: distinct ("au" -> 2) and identical ("aa" -> 1).
 *      * Maximum length: 50,000 characters.
 *    - Character code boundaries: Printable ASCII range (32 ' ' to 126 '~' -> max answer = 95).
 *
 * 3. Pitfalls & Sliding Window Traps (Edge Cases):
 *    - Left-Pointer Backward Jump Trap ("abba", "tmmzuxt"): Failing to use Math.max(left, lastSeen + 1)
 *      causes the left pointer to move backward and include old duplicates.
 *    - Naive Window Reset Trap ("dvdf", "anviaj"): Clearing the window on duplicate instead of sliding
 *      past the first occurrence of the duplicate character.
 *    - End-of-String Update Trap ("aab", "abcdefg"): Only updating maxLen when a duplicate is hit,
 *      forgetting to update when the longest substring extends to the end of the string.
 *    - Alphabet Array Size Trap ("a1! b2@ c3#"): Using int[26] instead of int[128] or Map/Set,
 *      causing ArrayIndexOutOfBoundsException on spaces, digits, or symbols.
 */
public class Test {

    private static final long TEST_TIMEOUT_MS = 100;

    /**
     * TestCase data model representing an isolated test scenario.
     */
    record TestCase(int id, String category, String description, String input, int expected) {
    }

    public static void main(String[] args) {
        Solution solution = new Solution();
        List<TestCase> testCases = buildTestCases();

        System.out.println("==========================================================================================================");
        System.out.println("            TEST RUNNER: LEETCODE #3 - LONGEST SUBSTRING WITHOUT REPEATING CHARACTERS                     ");
        System.out.println("==========================================================================================================\n");

        int passed = 0;
        int failed = 0;
        long totalTimeNs = 0;

        ExecutorService executor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "test-worker");
            t.setDaemon(true);
            return t;
        });

        try {
            for (TestCase tc : testCases) {
                long start = System.nanoTime();
                boolean isPassed = executeTestCase(solution, tc, executor);
                long elapsedNs = System.nanoTime() - start;
                totalTimeNs += elapsedNs;

                if (isPassed) {
                    passed++;
                } else {
                    failed++;
                }
            }
        } finally {
            executor.shutdownNow();
        }

        System.out.println("==========================================================================================================");
        System.out.println("                                            TEST SUMMARY                                                  ");
        System.out.println("==========================================================================================================");
        System.out.printf("Total Test Cases : %d%n", testCases.size());
        System.out.printf("PASSED           : %d%n", passed);
        System.out.printf("FAILED           : %d%n", failed);
        System.out.printf("Pass Rate        : %.2f%%%n", (passed * 100.0) / testCases.size());
        System.out.printf("Total Exec Time  : %.3f ms%n", totalTimeNs / 1_000_000.0);
        System.out.println("----------------------------------------------------------------------------------------------------------");

        if (passed == testCases.size()) {
            System.out.println(">>> [SUCCESS] TAT CA TEST CASES DA PASS! THUAT TOAN DAT CHUAN SENIOR PRODUCTION READY!");
        } else {
            System.out.println(">>> [NOTICE] CO TEST CASE FAILED. Hay kiem tra lai thuat toan trong Solution.java!");
        }
        System.out.println("==========================================================================================================\n");
    }

    /**
     * Executes a single test case with TLE guard and failure diagnostics.
     */
    private static boolean executeTestCase(Solution solution, TestCase tc, ExecutorService executor) {
        int actual;
        long start = System.nanoTime();

        Future<Integer> future = executor.submit(() -> solution.lengthOfLongestSubstring(tc.input));
        try {
            actual = future.get(TEST_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : s = %s%n", formatString(tc.input));
            System.out.printf("       Error    : Time Limit Exceeded (> %d ms) - Infinite loop or suboptimal O(N^2)/O(N^3) complexity!%n", TEST_TIMEOUT_MS);
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : s = %s%n", formatString(tc.input));
            System.out.printf("       Exception: %s - %s%n", cause.getClass().getSimpleName(), cause.getMessage());
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        } catch (Exception e) {
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : s = %s%n", formatString(tc.input));
            System.out.printf("       Exception: %s - %s%n", e.getClass().getSimpleName(), e.getMessage());
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        }

        long elapsedUs = (System.nanoTime() - start) / 1000;
        boolean isPassed = (actual == tc.expected);

        if (isPassed) {
            System.out.printf("[PASS] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input   : s = %-34s | Expected: %-4d | Actual: %-4d | Time: %d us%n%n",
                    formatString(tc.input), tc.expected, actual, elapsedUs);
            return true;
        } else {
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input   : s = %-34s | Expected: %-4d | Actual: %-4d | Time: %d us%n%n",
                    formatString(tc.input), tc.expected, actual, elapsedUs);
            return false;
        }
    }

    /**
     * Formats input string for console display, truncating overly long strings.
     */
    private static String formatString(String s) {
        if (s == null) {
            return "null";
        }
        if (s.length() <= 20) {
            return "\"" + s + "\" (len=" + s.length() + ")";
        }
        return String.format("\"%s...%s\" (len=%d)",
                s.substring(0, 8), s.substring(s.length() - 6), s.length());
    }

    /**
     * Constructs 25 independent test cases categorized across all quality dimensions.
     */
    private static List<TestCase> buildTestCases() {
        List<TestCase> list = new ArrayList<>();

        // =========================================================================
        // GROUP 1: LEETCODE STANDARD EXAMPLES
        // =========================================================================
        list.add(new TestCase(1, "LeetCode Examples", "Example 1: Chuỗi lặp chu kỳ \"abcabcbb\" -> \"abc\" (len = 3)",
                "abcabcbb", 3));

        list.add(new TestCase(2, "LeetCode Examples", "Example 2: Tất cả ký tự giống nhau \"bbbbb\" -> \"b\" (len = 1)",
                "bbbbb", 1));

        list.add(new TestCase(3, "LeetCode Examples", "Example 3: Phân biệt Substring vs Subsequence \"pwwkew\" -> \"wke\" (len = 3)",
                "pwwkew", 3));

        // =========================================================================
        // GROUP 2: BOUNDARY VALUE ANALYSIS (Empty, Single Char, Two Chars)
        // =========================================================================
        list.add(new TestCase(4, "BVA: Empty & Single", "Biên dưới: Chuỗi rỗng \"\" (length = 0) -> 0",
                "", 0));

        list.add(new TestCase(5, "BVA: Empty & Single", "Chuỗi 1 ký tự chữ cái \"a\" (length = 1) -> 1",
                "a", 1));

        list.add(new TestCase(6, "BVA: Empty & Single", "Bẫy kinh điển LeetCode: Chuỗi 1 khoảng trắng \" \" -> 1",
                " ", 1));

        list.add(new TestCase(7, "BVA: Two Characters", "2 ký tự khác nhau \"au\" -> Bẫy tính sai công thức (right - left + 1)",
                "au", 2));

        list.add(new TestCase(8, "BVA: Two Characters", "2 ký tự trùng nhau \"aa\" -> 1",
                "aa", 1));

        // =========================================================================
        // GROUP 3: EQUIVALENCE PARTITIONING (Unique, Alternating, ASCII Symbols)
        // =========================================================================
        list.add(new TestCase(9, "EP: All Unique", "Toàn bộ ký tự khác nhau \"abcdefg\" -> Độ dài bằng cả chuỗi (7)",
                "abcdefg", 7));

        list.add(new TestCase(10, "EP: Alternating", "Đan xen 2 ký tự liên tục \"abababab\" -> \"ab\" (len = 2)",
                "abababab", 2));

        list.add(new TestCase(11, "EP: Case Sensitive", "Phân biệt chữ hoa và chữ thường \"aAbBcC\" -> 6",
                "aAbBcC", 6));

        list.add(new TestCase(12, "EP: Mixed ASCII", "Kết hợp chữ, số, ký hiệu và dấu cách \"a1! b2@ c3#\" -> \"a1! b2@\" (len = 7)",
                "a1! b2@ c3#", 7));

        list.add(new TestCase(13, "EP: Multiple Spaces", "Nhiều khoảng trắng liên tiếp \"   \" -> 1",
                "   ", 1));

        list.add(new TestCase(14, "EP: Special Symbols", "Chuỗi toàn ký hiệu đặc biệt \"~!@#$%^&*()_+\" -> 13",
                "~!@#$%^&*()_+", 13));

        // =========================================================================
        // GROUP 4: SLIDING WINDOW TRAPS & EDGE CASES
        // =========================================================================
        list.add(new TestCase(15, "Traps: Left Pointer", "Bẫy lùi con trỏ left \"abba\" -> Quên Math.max(left, ...) sẽ ra 3 thay vì 2",
                "abba", 2));

        list.add(new TestCase(16, "Traps: Left Pointer", "Bẫy lùi con trỏ left nâng cao \"tmmzuxt\" -> \"mzuxt\" (len = 5)",
                "tmmzuxt", 5));

        list.add(new TestCase(17, "Traps: Window Reset", "Bẫy xóa trắng cửa sổ khi gặp trùng \"dvdf\" -> Phải trượt sang \"vdf\" (len = 3)",
                "dvdf", 3));

        list.add(new TestCase(18, "Traps: Window Reset", "Trùng ký tự đầu tiên ở giữa chuỗi \"anviaj\" -> \"nviaj\" (len = 5)",
                "anviaj", 5));

        list.add(new TestCase(19, "Traps: Tail Update", "Substring dài nhất nằm ở cuối \"aab\" -> \"ab\" (len = 2)",
                "aab", 2));

        list.add(new TestCase(20, "Traps: Head Update", "Substring dài nhất nằm ở đầu \"baa\" -> \"ba\" (len = 2)",
                "baa", 2));

        list.add(new TestCase(21, "Traps: Mid Overlap", "Chuỗi kiểm thử trong Solution.main \"abcbdefg\" -> \"cbdefg\" (len = 6)",
                "abcbdefg", 6));

        list.add(new TestCase(22, "Traps: Long Tail", "Trùng sớm rồi kéo dài đến hết chuỗi \"abcdeafghij\" -> \"bcdeafghij\" (len = 10)",
                "abcdeafghij", 10));

        // =========================================================================
        // GROUP 5: STRESS & CONSTRAINTS (Max Length = 50,000, Max Printable ASCII = 95)
        // =========================================================================
        String fiftyThousandSame = "a".repeat(50_000);
        list.add(new TestCase(23, "Stress: Max Length", "Biên trên 50,000 ký tự giống hệt nhau 'a' -> 1",
                fiftyThousandSame, 1));

        // 95 printable ASCII chars from code 32 (' ') to 126 ('~')
        StringBuilder allPrintableAscii = new StringBuilder(95);
        for (int c = 32; c <= 126; c++) {
            allPrintableAscii.append((char) c);
        }
        String ascii95 = allPrintableAscii.toString();

        StringBuilder fiftyThousandCycled = new StringBuilder(50_000);
        while (fiftyThousandCycled.length() < 50_000) {
            int remaining = 50_000 - fiftyThousandCycled.length();
            fiftyThousandCycled.append(ascii95, 0, Math.min(95, remaining));
        }
        list.add(new TestCase(24, "Stress: Max Length", "Cực đại 50,000 ký tự lặp chu kỳ 95 ký tự ASCII in được -> 95",
                fiftyThousandCycled.toString(), 95));

        // 94 printable ASCII chars cycled for 49,999 chars + '~' (char 126) only at the very last position
        String ascii94 = ascii95.substring(0, 94);
        StringBuilder fiftyThousandPeakAtEnd = new StringBuilder(50_000);
        while (fiftyThousandPeakAtEnd.length() < 49_999) {
            int remaining = 49_999 - fiftyThousandPeakAtEnd.length();
            fiftyThousandPeakAtEnd.append(ascii94, 0, Math.min(94, remaining));
        }
        fiftyThousandPeakAtEnd.append('~');
        list.add(new TestCase(25, "Stress: Max Length", "50,000 ký tự mà cửa sổ lớn nhất (95) chỉ xuất hiện ở đúng ký tự cuối cùng",
                fiftyThousandPeakAtEnd.toString(), 95));

        return list;
    }
}
