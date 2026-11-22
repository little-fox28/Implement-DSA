package Leetcode.easy.MergeTwoSortedLists;

import static utils.ListNodeUtils.*;

import Leetcode.medium.AddTwoNumber.ListNode;

public class Solution {
    /**
     * Approach 1: Iterative In-Place Merge (Production Recommended)
     *
     * Time Complexity:  O(n + m) - Traverses each node in both lists at most once.
     * Space Complexity: O(1)     - Only allocates a single dummy node; reuses existing nodes in-place.
     *
     * Pros:
     * - Stack-safe: Uses constant call stack space, completely immune to StackOverflowError on large inputs.
     * - Memory & GC efficient: Zero extra heap allocations inside the loop, minimizing Garbage Collector pressure.
     * - High performance: No method call overhead; easy to inspect and debug in a single stack frame.
     *
     * Cons:
     * - Slightly more verbose than the recursive approach due to explicit pointer management (dummy & current).
     * - Destructive (in-place mutation): Modifies the .next pointers of the original input lists.
     */
    public ListNode mergeTwoListsIterativeSolution(ListNode list1, ListNode list2) {
        ListNode result = new ListNode(0);
        ListNode current = result;

        while (list1 != null && list2 != null) {
            if (list1.val <= list2.val) {
                current.next = list1;
                list1 = list1.next;
            } else {
                current.next = list2;
                list2 = list2.next;
            }
            current = current.next;
        }

        current.next = (list1 != null) ? list1 : list2;
        return result.next;
    }

    /**
     * Approach 2: Recursive In-Place Merge
     *
     * Time Complexity:  O(n + m) - Makes one recursive call per node across both lists.
     * Space Complexity: O(n + m) - Consumes O(n + m) call stack frames due to recursion depth.
     *
     * Pros:
     * - Concise and expressive: Directly mirrors the mathematical inductive definition of merging two lists.
     * - No dummy node or extra tracking pointers required.
     *
     * Cons:
     * - Not production-safe for large lists: JVM does not support Tail-Call Optimization (TCO),
     *   so deep lists (e.g., > 5,000-10,000 nodes) will throw a java.lang.StackOverflowError.
     * - Higher runtime overhead: Pushing and popping stack frames for every node is slower than a tight loop.
     * - Harder to debug on deep call stacks and also mutates the input lists in-place.
     */
    public ListNode mergeTwoListsRecursiveSolution(ListNode list1, ListNode list2) {
        if (list1 == null) {
            return list2;
        }

        if (list2 == null) {
            return list1;
        }

        if (list1.val <= list2.val) {
            list1.next = mergeTwoListsRecursiveSolution(list1.next, list2);
            return list1;
        } else {
            list2.next = mergeTwoListsRecursiveSolution(list2.next, list1);
            return list2;
        }
    }

    public static void main(String[] args) {
        Solution solution = new Solution();
        ListNode list1 = new ListNode(1, new ListNode(10));
        ListNode list2 = new ListNode(1, new ListNode(2, new ListNode(3, new ListNode(4, new ListNode(5, new ListNode(6))))));
        ListNode result = solution.mergeTwoListsIterativeSolution(list1, list2);
        travlerListNode(result);
    }
}
