package Leetcode.easy.ValidParentheses;

import java.util.LinkedList;
import java.util.Stack;

public class Solution {
    private char getParentheses(char s) {
        return switch (s) {
            case '[' -> ']';
            case '(' -> ')';
            case '{' -> '}';
            default -> 0;
        };
    }
    // 4ms
    public boolean isValidStackSolution(String s) {
        Stack<Character> stack = new Stack<>();
        for (int i = 0; i < s.length(); i++) {
            if (getParentheses(s.charAt(i)) != 0) {
                stack.push(s.charAt(i));
            } else {
                if (stack.isEmpty()) {
                    return false;
                }
                if (s.charAt(i) != getParentheses(stack.pop())){
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

    // 1ms
    public boolean isValid(String s) {
        // Use `x & 1` to check for parity instead of `x % 2`
        if ((s.length() & 1) == 1) {
            return false;
        }

        char[] newS = s.toCharArray();
        int i = 0;

        for (char c : newS) {
            if ((c & 3) != 1) {
                 newS[i++] = c;
            } else if (i == 0 || ((c - newS[--i] + 1) >> 1) != 1) {
                return false;
            }
        }
        return i == 0;
    }

    public static void main(String[] args) {
        Solution solution = new Solution();
        solution.isValid("(){}[]<>");
    }
}
