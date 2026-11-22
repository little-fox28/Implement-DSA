package Leetcode.easy.MergeTwoSortedLists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import Leetcode.medium.AddTwoNumber.ListNode;

/**
 * Senior Java Tester & Senior Developer Test Suite for LeetCode #21: Merge Two Sorted Lists.
 *
 * Test Design Methodology:
 * 1. Equivalence Partitioning (EP):
 *    - EP-1: Interleaved sorted lists (e.g., [1,2,4] + [1,3,4] -> [1,1,2,3,4,4]).
 *    - EP-2: Strictly disjoint ranges (all elements of list1 < list2, and all list2 < list1).
 *    - EP-3: Duplicate values across both lists (e.g., [2,2,2] + [2,2,2]).
 *    - EP-4: Negative numbers, zero, and positive numbers combined.
 *    - EP-5: Asymmetric lengths (1 node vs many nodes, absorbed at head, middle, or tail).
 *
 * 2. Boundary Value Analysis (BVA):
 *    - List length constraints (0 <= length <= 50):
 *      * Minimum length: 0 nodes (null) + 0 nodes (null) -> null.
 *      * Empty vs Non-empty: 0 nodes + 1 node, 1 node + 0 nodes, 0 nodes + 50 nodes.
 *      * Maximum length: 50 nodes + 50 nodes -> 100 nodes total.
 *    - Node value constraints (-100 <= Node.val <= 100):
 *      * Lower bound: -100.
 *      * Zero bound: 0.
 *      * Upper bound: 100.
 *
 * 3. Pitfalls & Tricky Traps (Edge Cases):
 *    - NullPointerException (NPE) Trap: Accessing list1.val or list1.next when list1 or list2 is null.
 *    - Infinite Loop (TLE) Trap: Forgetting to advance list1 = list1.next or list2 = list2.next,
 *      or not advancing the tail pointer.
 *    - Lost Remainder Tail Trap: Loop stops when one list reaches null, forgetting to attach the remaining
 *      nodes of the other non-empty list.
 *    - Cycle Creation Trap: Splicing nodes in-place without updating pointers properly, creating a cycle.
 */
public class Test {

    private static final int MAX_SAFE_LIST_LENGTH = 110;
    private static final long TEST_TIMEOUT_MS = 25;

    /**
     * TestCase data model representing an isolated test scenario.
     */
    record TestCase(int id, String category, String description, int[] list1, int[] list2, int[] expected) {
    }

    public static void main(String[] args) {
        Solution solution = new Solution();
        List<TestCase> testCases = buildTestCases();

        System.out.println("==========================================================================================================");
        System.out.println("                       TEST RUNNER: LEETCODE #21 - MERGE TWO SORTED LISTS                                 ");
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
     * Executes a single test case with TLE (infinite loop) guard, cycle detection, and failure diagnostics.
     */
    private static boolean executeTestCase(Solution solution, TestCase tc, ExecutorService executor) {
        ListNode head1 = toListNode(tc.list1);
        ListNode head2 = toListNode(tc.list2);

        ListNode actualNode;
        long start = System.nanoTime();

        Future<ListNode> future = executor.submit(() -> solution.mergeTwoListsRecursiveSolution(head1, head2));
        try {
            actualNode = future.get(TEST_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : list1 = %s, list2 = %s%n", formatArray(tc.list1), formatArray(tc.list2));
            System.out.printf("       Error    : Time Limit Exceeded (> %d ms) - Infinite loop detected in mergeTwoLists!%n", TEST_TIMEOUT_MS);
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : list1 = %s, list2 = %s%n", formatArray(tc.list1), formatArray(tc.list2));
            System.out.printf("       Exception: %s - %s%n", cause.getClass().getSimpleName(), cause.getMessage());
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        } catch (Exception e) {
            long elapsedUs = (System.nanoTime() - start) / 1000;
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : list1 = %s, list2 = %s%n", formatArray(tc.list1), formatArray(tc.list2));
            System.out.printf("       Exception: %s - %s%n", e.getClass().getSimpleName(), e.getMessage());
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        }

        long elapsedUs = (System.nanoTime() - start) / 1000;

        int[] actual;
        try {
            actual = toArraySafe(actualNode);
        } catch (IllegalStateException cycleEx) {
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input    : list1 = %s, list2 = %s%n", formatArray(tc.list1), formatArray(tc.list2));
            System.out.printf("       Error    : %s%n", cycleEx.getMessage());
            System.out.printf("       Duration : %d us%n%n", elapsedUs);
            return false;
        }

        boolean isPassed = Arrays.equals(tc.expected, actual);

        if (isPassed) {
            System.out.printf("[PASS] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input   : list1 = %-22s | list2 = %-22s%n", formatArray(tc.list1), formatArray(tc.list2));
            System.out.printf("       Expected: %-30s | Actual: %-22s | Time: %d us%n%n",
                    formatArray(tc.expected), formatArray(actual), elapsedUs);
            return true;
        } else {
            System.out.printf("[FAIL] #%02d | %-22s | %s%n", tc.id, tc.category, tc.description);
            System.out.printf("       Input   : list1 = %-22s | list2 = %-22s%n", formatArray(tc.list1), formatArray(tc.list2));
            System.out.printf("       Expected: %-30s | Actual: %-22s | Time: %d us%n%n",
                    formatArray(tc.expected), formatArray(actual), elapsedUs);
            return false;
        }
    }

    /**
     * Helper: Converts an int[] array into a singly-linked ListNode chain (empty array -> null).
     */
    private static ListNode toListNode(int[] values) {
        if (values == null || values.length == 0) {
            return null;
        }
        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;
        for (int v : values) {
            curr.next = new ListNode(v);
            curr = curr.next;
        }
        return dummy.next;
    }

    /**
     * Helper: Converts a ListNode chain back to int[] (null -> empty int[0]) with cycle guard.
     */
    private static int[] toArraySafe(ListNode head) {
        if (head == null) {
            return new int[0];
        }
        List<Integer> values = new ArrayList<>();
        ListNode curr = head;
        int steps = 0;
        while (curr != null) {
            if (steps > MAX_SAFE_LIST_LENGTH) {
                throw new IllegalStateException(
                        "Cycle or infinite list detected in returned ListNode (> " + MAX_SAFE_LIST_LENGTH + " nodes)!");
            }
            values.add(curr.val);
            curr = curr.next;
            steps++;
        }
        return values.stream().mapToInt(Integer::intValue).toArray();
    }

    /**
     * Formats an int[] array for clean console display, truncating overly long arrays.
     */
    private static String formatArray(int[] arr) {
        if (arr == null) {
            return "null";
        }
        if (arr.length <= 8) {
            return Arrays.toString(arr);
        }
        return String.format("[%d, %d, %d, ... %d, %d] (len=%d)",
                arr[0], arr[1], arr[2], arr[arr.length - 2], arr[arr.length - 1], arr.length);
    }

    /**
     * Constructs comprehensive independent test cases categorized across all quality dimensions.
     */
    private static List<TestCase> buildTestCases() {
        List<TestCase> list = new ArrayList<>();

        // =========================================================================
        // GROUP 1: LEETCODE STANDARD EXAMPLES
        // =========================================================================
        list.add(new TestCase(1, "LeetCode Examples", "Example 1: Trộn 2 danh sách đan xen có phần tử trùng [1,2,4] & [1,3,4]",
                new int[]{1, 2, 4}, new int[]{1, 3, 4}, new int[]{1, 1, 2, 3, 4, 4}));

        list.add(new TestCase(2, "LeetCode Examples", "Example 2: Cả 2 danh sách đều rỗng [] & [] -> []",
                new int[]{}, new int[]{}, new int[]{}));

        list.add(new TestCase(3, "LeetCode Examples", "Example 3: list1 rỗng [], list2 có 1 phần tử [0] -> [0]",
                new int[]{}, new int[]{0}, new int[]{0}));

        // =========================================================================
        // GROUP 2: BOUNDARY VALUE ANALYSIS (Empty Lists, Single Node, Value Limits)
        // =========================================================================
        list.add(new TestCase(4, "BVA: Empty & Single", "list1 có 1 phần tử [0], list2 rỗng [] -> [0]",
                new int[]{0}, new int[]{}, new int[]{0}));

        list.add(new TestCase(5, "BVA: Empty & Single", "list1 có nhiều phần tử [1,3,5], list2 rỗng []",
                new int[]{1, 3, 5}, new int[]{}, new int[]{1, 3, 5}));

        list.add(new TestCase(6, "BVA: Empty & Single", "1 node + 1 node bằng nhau: [5] & [5] -> [5, 5]",
                new int[]{5}, new int[]{5}, new int[]{5, 5}));

        list.add(new TestCase(7, "BVA: Empty & Single", "1 node + 1 node (list1 < list2): [1] & [2] -> [1, 2]",
                new int[]{1}, new int[]{2}, new int[]{1, 2}));

        list.add(new TestCase(8, "BVA: Empty & Single", "1 node + 1 node (list1 > list2): [2] & [1] -> [1, 2]",
                new int[]{2}, new int[]{1}, new int[]{1, 2}));

        list.add(new TestCase(9, "BVA: Value Limits", "Biên giá trị Node.val (-100 và 100): [-100, 0, 100] & [-100, 0, 100]",
                new int[]{-100, 0, 100}, new int[]{-100, 0, 100}, new int[]{-100, -100, 0, 0, 100, 100}));

        // =========================================================================
        // GROUP 3: EQUIVALENCE PARTITIONING (Zipper, Disjoint, Duplicates, Negatives)
        // =========================================================================
        list.add(new TestCase(10, "EP: Alternating", "Đan xen khóa kéo hoàn hảo (list1 bắt đầu trước): [1,3,5,7] & [2,4,6,8]",
                new int[]{1, 3, 5, 7}, new int[]{2, 4, 6, 8}, new int[]{1, 2, 3, 4, 5, 6, 7, 8}));

        list.add(new TestCase(11, "EP: Alternating", "Đan xen khóa kéo hoàn hảo (list2 bắt đầu trước): [2,4,6,8] & [1,3,5,7]",
                new int[]{2, 4, 6, 8}, new int[]{1, 3, 5, 7}, new int[]{1, 2, 3, 4, 5, 6, 7, 8}));

        list.add(new TestCase(12, "EP: Disjoint Ranges", "Toàn bộ list1 < list2: [1,2,3] & [4,5,6] -> Nối đuôi trực tiếp",
                new int[]{1, 2, 3}, new int[]{4, 5, 6}, new int[]{1, 2, 3, 4, 5, 6}));

        list.add(new TestCase(13, "EP: Disjoint Ranges", "Toàn bộ list2 < list1: [4,5,6] & [1,2,3] -> list2 đứng trước hoàn toàn",
                new int[]{4, 5, 6}, new int[]{1, 2, 3}, new int[]{1, 2, 3, 4, 5, 6}));

        list.add(new TestCase(14, "EP: All Duplicates", "Tất cả phần tử ở cả 2 danh sách đều giống hệt nhau: [2,2,2] & [2,2,2]",
                new int[]{2, 2, 2}, new int[]{2, 2, 2}, new int[]{2, 2, 2, 2, 2, 2}));

        list.add(new TestCase(15, "EP: Negative Values", "Cả hai danh sách chỉ chứa số âm: [-50,-30,-10] & [-40,-20,-5]",
                new int[]{-50, -30, -10}, new int[]{-40, -20, -5}, new int[]{-50, -40, -30, -20, -10, -5}));

        list.add(new TestCase(16, "EP: Mixed Signs", "Kết hợp số âm, số 0 và số dương: [-10,-3,0,5] & [-5,0,2,8]",
                new int[]{-10, -3, 0, 5}, new int[]{-5, 0, 2, 8}, new int[]{-10, -5, -3, 0, 0, 2, 5, 8}));

        // =========================================================================
        // GROUP 4: TRAPS & EDGE CASES (Asymmetric Lengths & Remainder Tail Splicing)
        // =========================================================================
        list.add(new TestCase(17, "Traps: Tail Splicing", "list1 chỉ 1 phần tử nhỏ nhất [1], list2 dài [2,3,4,5,6] -> Bẫy sót đuôi list2",
                new int[]{1}, new int[]{2, 3, 4, 5, 6}, new int[]{1, 2, 3, 4, 5, 6}));

        list.add(new TestCase(18, "Traps: Tail Splicing", "list1 chỉ 1 phần tử lớn nhất [10], list2 dài [1,2,3,4,5] -> Chèn cuối cùng",
                new int[]{10}, new int[]{1, 2, 3, 4, 5}, new int[]{1, 2, 3, 4, 5, 10}));

        list.add(new TestCase(19, "Traps: Tail Splicing", "list1 dài [1,2,3,4,5], list2 chỉ 1 phần tử lớn nhất [10] -> Bẫy sót đuôi list1",
                new int[]{1, 2, 3, 4, 5}, new int[]{10}, new int[]{1, 2, 3, 4, 5, 10}));

        list.add(new TestCase(20, "Traps: Mid Insertion", "list1 chỉ 1 phần tử [4] chèn vào giữa list2 [1,2,3,5,6]",
                new int[]{4}, new int[]{1, 2, 3, 5, 6}, new int[]{1, 2, 3, 4, 5, 6}));

        list.add(new TestCase(21, "Traps: Sandwich", "list1 bọc đầu và cuối [1,10], toàn bộ list2 [2,3,4,5] nằm lọt ở giữa",
                new int[]{1, 10}, new int[]{2, 3, 4, 5}, new int[]{1, 2, 3, 4, 5, 10}));

        list.add(new TestCase(22, "Traps: Plateau Runs", "Các cụm số trùng nhau liên tiếp: [1,1,1,5,5] & [1,2,5,5,6]",
                new int[]{1, 1, 1, 5, 5}, new int[]{1, 2, 5, 5, 6}, new int[]{1, 1, 1, 1, 2, 5, 5, 5, 5, 6}));

        // =========================================================================
        // GROUP 5: STRESS & CONSTRAINTS (Max Length = 50 nodes per list -> 100 nodes)
        // =========================================================================
        int[] fiftyEvens = new int[50];
        int[] fiftyOdds = new int[50];
        int[] hundredMerged = new int[100];
        for (int i = 0; i < 50; i++) {
            fiftyEvens[i] = (i * 2) - 50;     // -50, -48, ..., 48
            fiftyOdds[i] = (i * 2) - 49;      // -49, -47, ..., 49
            hundredMerged[i * 2] = fiftyEvens[i];
            hundredMerged[i * 2 + 1] = fiftyOdds[i];
        }

        // 23. 50 nodes + empty list
        list.add(new TestCase(23, "Stress: Max Length", "Biên trên 50 nodes + 0 nodes (rỗng) -> Giữ nguyên 50 nodes",
                fiftyEvens, new int[]{}, fiftyEvens));

        // 24. 50 nodes + 50 nodes interleaved -> 100 nodes
        list.add(new TestCase(24, "Stress: Max Length", "Cực đại 50 nodes chẵn + 50 nodes lẻ đan xen -> 100 nodes",
                fiftyEvens, fiftyOdds, hundredMerged));

        // 25. 50 nodes of -100 + 50 nodes of 100 -> 100 nodes
        int[] fiftyMin = new int[50];
        Arrays.fill(fiftyMin, -100);
        int[] fiftyMax = new int[50];
        Arrays.fill(fiftyMax, 100);
        int[] hundredMinMax = new int[100];
        Arrays.fill(hundredMinMax, 0, 50, -100);
        Arrays.fill(hundredMinMax, 50, 100, 100);
        list.add(new TestCase(25, "Stress: Max Length", "Cực đại 50 nodes (-100) + 50 nodes (100) -> 100 nodes",
                fiftyMin, fiftyMax, hundredMinMax));

        return list;
    }
}
