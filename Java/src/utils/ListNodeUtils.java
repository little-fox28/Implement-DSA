package utils;

import Leetcode.medium.AddTwoNumber.ListNode;

public class ListNodeUtils {

    public static void travlerListNode(ListNode head) {
        if (head == null) {
            System.out.println("Result: null");
            return;
        }
        StringBuilder sb = new StringBuilder("Result: [");
        ListNode curr = head;
        while (curr != null) {
            sb.append(curr.val);
            if (curr.next != null) {
                sb.append(", ");
            }
            curr = curr.next;
        }
        sb.append("]");
        System.out.println(sb);
    }

    public static ListNode createListNode(int... values) {
        if (values == null || values.length == 0) {
            return null;
        }
        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;
        for (int val : values) {
            curr.next = new ListNode(val);
            curr = curr.next;
        }
        return dummy.next;
    }
}
