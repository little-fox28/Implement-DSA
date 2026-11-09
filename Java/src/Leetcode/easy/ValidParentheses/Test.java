package Leetcode.easy.ValidParentheses;

import java.util.ArrayList;
import java.util.List;

/**
 * Senior Java Tester & Senior Developer Test Suite for LeetCode #20: Valid Parentheses.
 *
 * Test Design Methodology:
 * 1. Equivalence Partitioning (EP):
 *    - EP-1: Valid sequential pairs (e.g., "()[]{}").
 *    - EP-2: Valid deeply nested pairs (e.g., "({[()]})").
 *    - EP-3: Valid hybrid nested & sequential combinations (e.g., "{[()()]}()[]{({})}").
 *    - EP-4: Invalid mismatched bracket types (e.g., "(]", "{]", "[}").
 *    - EP-5: Invalid interleaved/crossed order (e.g., "([)]", "{[(])}").
 *
 * 2. Boundary Value Analysis (BVA):
 *    - String length constraints (1 <= s.length <= 10,000):
 *      * Minimum length: s.length = 1 ("(", ")", "[", "]", "{", "}") -> always false.
 *      * Minimum valid length: s.length = 2 ("()", "[]", "{}").
 *      * Maximum odd length near upper bound: s.length = 9,999 -> false.
 *      * Maximum constraint length: s.length = 10,000 (deeply nested & alternating).
 *
 * 3. Pitfalls & Tricky Traps (Edge Cases):
 *    - Empty Stack Pop Trap: Closing bracket encountered when stack is empty (e.g., ")()", "()[]{}}").
 *    - Unclosed Opening Trap: Stack non-empty after loop finishes (e.g., "(()", "((({{{[[[").
 *    - ASCII Math Traps:
 *      * Inverted pair trap: ")(" -> abs(')' - '(') == 1, catches naive Math.abs() checks.
 *      * ASCII sum collision trap: '[' (91) + '}' (125) == 216 == '{' (123) + ']' (93),
 *        catches naive ASCII sum/XOR accumulator solutions on "[}" or "{]".
 *      * Equal count trap: "([}}])" has even length, but mismatched inner pairs.
 */
public class Test {

    /**
     * TestCase data model representing an isolated test scenario.
     */
    record TestCase(int id, String category, String description, String input, boolean expected) {
    }

    public static void main(String[] args) {
        Solution solution = new Solution();
        List<TestCase> testCases = buildTestCases();

        System.out.println("==========================================================================================================");
        System.out.println("                        TEST RUNNER: LEETCODE #20 - VALID PARENTHESES                                     ");
        System.out.println("==========================================================================================================\n");

        int passed = 0;
        int failed = 0;
        long totalTimeNs = 0;

        for (TestCase tc : testCases) {
            long start = System.nanoTime();
            boolean isPassed = executeTestCase(solution, tc);
            long elapsedNs = System.nanoTime() - start;
            totalTimeNs += elapsedNs;

            if (isPassed) {
                passed++;
            } else {
                failed++;
            }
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
     * Executes a single test case with microsecond timing and failure diagnostics.
     */
    private static boolean executeTestCase(Solution solution, TestCase tc) {
        boolean actual;
        long start = System.nanoTime();

        try {
            // Switch between solution.isValidStackSolution(tc.input) and solution.isValidASCIIMathSolution(tc.input)
            actual = solution.isValid(tc.input);
        } catch (Exception e) {
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : %s%n", formatInputForDisplay(tc.input));
            System.out.printf("       Exception: %s - %s%n", e.getClass().getSimpleName(), e.getMessage());
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        }

        long elapsedUs = (System.nanoTime() - start) / 1000;
        boolean isPassed = (actual == tc.expected);

        if (isPassed) {
            System.out.printf("[PASS] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input: %-27s | Expected: %-5b | Actual: %-5b | Time: %d us%n%n",
                    formatInputForDisplay(tc.input), tc.expected, actual, elapsedUs);
            return true;
        } else {
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input: %-27s | Expected: %-5b | Actual: %-5b | Time: %d us%n%n",
                    formatInputForDisplay(tc.input), tc.expected, actual, elapsedUs);
            return false;
        }
    }

    /**
     * Formats the input string for clean console printing, truncating very long strings.
     */
    private static String formatInputForDisplay(String s) {
        if (s == null) {
            return "null";
        }
        if (s.length() <= 20) {
            return "\"" + s + "\"";
        }
        return String.format("\"%s...%s\" (len=%d)",
                s.substring(0, 8), s.substring(s.length() - 8), s.length());
    }

    /**
     * Constructs comprehensive independent test cases categorized across all quality dimensions.
     */
    private static List<TestCase> buildTestCases() {
        List<TestCase> list = new ArrayList<>();

        // =========================================================================
        // GROUP 1: LEETCODE STANDARD EXAMPLES
        // =========================================================================
        list.add(new TestCase(1, "LeetCode Examples", "Example 1: Cặp ngoặc tròn đơn giản '()'",
                "()", true));
        list.add(new TestCase(2, "LeetCode Examples", "Example 2: Ba loại cặp ngoặc nối tiếp '()[]{}'",
                "()[]{}", true));
        list.add(new TestCase(3, "LeetCode Examples", "Example 3: Mở ngoặc tròn nhưng đóng ngoặc vuông '(]'",
                "(]", false));
        list.add(new TestCase(4, "LeetCode Examples", "Example 4: Ngoặc vuông lồng trong ngoặc tròn '([])'",
                "([])", true));
        list.add(new TestCase(5, "LeetCode Examples", "Example 5: Ngoặc đan chéo sai thứ tự LIFO '([)]'",
                "([)]", false));

        // =========================================================================
        // GROUP 2: BOUNDARY VALUE ANALYSIS (Min Length = 1 & Length = 2)
        // =========================================================================
        list.add(new TestCase(6, "BVA: Min Length (1)", "Biên dưới s.length = 1: Chỉ 1 ngoặc mở '('",
                "(", false));
        list.add(new TestCase(7, "BVA: Min Length (1)", "Biên dưới s.length = 1: Chỉ 1 ngoặc đóng ')'",
                ")", false));
        list.add(new TestCase(8, "BVA: Min Length (1)", "Biên dưới s.length = 1: Chỉ 1 ngoặc mở '['",
                "[", false));
        list.add(new TestCase(9, "BVA: Min Length (1)", "Biên dưới s.length = 1: Chỉ 1 ngoặc đóng '}'",
                "}", false));
        list.add(new TestCase(10, "BVA: Length = 2", "Cặp ngoặc vuông hợp lệ '[]'",
                "[]", true));
        list.add(new TestCase(11, "BVA: Length = 2", "Cặp ngoặc nhọn hợp lệ '{}'",
                "{}", true));
        list.add(new TestCase(12, "BVA: Length = 2", "Hai ngoặc mở giống nhau '(('",
                "((", false));
        list.add(new TestCase(13, "BVA: Length = 2", "Hai ngoặc đóng giống nhau '))'",
                "))", false));

        // =========================================================================
        // GROUP 3: EQUIVALENCE PARTITIONING (Valid Nested & Sequential Patterns)
        // =========================================================================
        list.add(new TestCase(14, "EP: Valid Patterns", "Lồng nhau 3 cấp độ chuẩn '({[]})'",
                "({[]})", true));
        list.add(new TestCase(15, "EP: Valid Patterns", "Lồng nhau sâu nhiều tầng '({[([{}])]})'",
                "({[([{}])]})", true));
        list.add(new TestCase(16, "EP: Valid Patterns", "Kết hợp vừa lồng nhau vừa nối tiếp '{[()()]}()[]{({})}'",
                "{[()()]}()[]{({})}", true));
        list.add(new TestCase(17, "EP: Valid Patterns", "Một loại ngoặc lồng nhau nhiều lần '(((())))'",
                "(((())))", true));

        // =========================================================================
        // GROUP 4: STACK TRAPS (Empty Stack Pop, Unclosed Stack, Crossed Order)
        // =========================================================================
        list.add(new TestCase(18, "Traps: Empty Stack", "Ngoặc đóng xuất hiện ngay đầu chuỗi ')()'",
                ")()", false));
        list.add(new TestCase(19, "Traps: Empty Stack", "Dư 1 ngoặc đóng ở cuối khi stack đã rỗng '()[]{}}'",
                "()[]{}}", false));
        list.add(new TestCase(20, "Traps: Empty Stack", "Đóng nhiều hơn mở ở giữa chuỗi '())(()'",
                "())(()", false));
        list.add(new TestCase(21, "Traps: Unclosed Stack", "Thiếu 1 ngoặc đóng ở cuối '(()'",
                "(()", false));
        list.add(new TestCase(22, "Traps: Unclosed Stack", "Hợp lệ ở đầu nhưng dư 1 ngoặc mở ở cuối '()[]{}{'",
                "()[]{}{", false));
        list.add(new TestCase(23, "Traps: Unclosed Stack", "Toàn bộ là ngoặc mở '((({{{[[['",
                "((({{{[[[", false));
        list.add(new TestCase(24, "Traps: Crossed Order", "Đan chéo 3 tầng '{[(])}'",
                "{[(])}", false));

        // =========================================================================
        // GROUP 5: ASCII MATH TRAPS (Inverted Diff & ASCII Sum Collisions)
        // =========================================================================
        list.add(new TestCase(25, "Traps: ASCII Math", "Bẫy Math.abs: ')(' có |41 - 40| = 1 nhưng ngược chiều",
                ")(", false));
        list.add(new TestCase(26, "Traps: ASCII Math", "Bẫy Math.abs: '][' có |93 - 91| = 2 nhưng ngược chiều",
                "][", false));
        list.add(new TestCase(27, "Traps: ASCII Math", "Bẫy Math.abs: '}{' có |125 - 123| = 2 nhưng ngược chiều",
                "}{", false));
        list.add(new TestCase(28, "Traps: ASCII Math", "Bẫy tổng ASCII: '[}' (91 + 125 = 216) trùng tổng với '{]'",
                "[}", false));
        list.add(new TestCase(29, "Traps: ASCII Math", "Bẫy tổng ASCII: '{]' (123 + 93 = 216) nhưng lệch loại ngoặc",
                "{]", false));
        list.add(new TestCase(30, "Traps: ASCII Math", "Bẫy đối xứng giả: '([}}])' chẵn ký tự nhưng sai cặp bên trong",
                "([}}])", false));

        // =========================================================================
        // GROUP 6: STRESS & CONSTRAINTS (Upper Bound: s.length = 10,000)
        // =========================================================================
        // 31. Max length 10,000: 5,000 '(' followed by 5,000 ')'
        String maxNestedValid = "(".repeat(5000) + ")".repeat(5000);
        list.add(new TestCase(31, "Stress & Constraints", "Biên trên 10,000 ký tự lồng nhau hoàn toàn (5000 mở + 5000 đóng)",
                maxNestedValid, true));

        // 32. Max length 10,000: "()[]{}" repeated + "()[]" -> 10,000 chars
        String maxSequentialValid = "()".repeat(5000);
        list.add(new TestCase(32, "Stress & Constraints", "Biên trên 10,000 ký tự nối tiếp liên tục ('()' * 5000)",
                maxSequentialValid, true));

        // 33. Max length 10,000: All opening '(' -> Stack reaches 10,000 elements, returns false
        String maxAllOpen = "(".repeat(10000);
        list.add(new TestCase(33, "Stress & Constraints", "Biên trên 10,000 ký tự toàn ngoặc mở '(' (Test tràn bộ nhớ Stack)",
                maxAllOpen, false));

        // 34. Max length 10,000: 5,000 '(' + 4,999 ')' + ']' (Mismatch at the very last character)
        String maxMismatchAtEnd = "(".repeat(5000) + ")".repeat(4999) + "]";
        list.add(new TestCase(34, "Stress & Constraints", "Biên trên 10,000 ký tự nhưng sai đúng ký tự thứ 10,000",
                maxMismatchAtEnd, false));

        // 35. Max odd length 9,999: 5,000 '(' + 4,999 ')'
        String maxOddLength = "(".repeat(5000) + ")".repeat(4999);
        list.add(new TestCase(35, "Stress & Constraints", "Độ dài lẻ lớn nhất 9,999 ký tự (5000 mở + 4999 đóng)",
                maxOddLength, false));

        return list;
    }
}
