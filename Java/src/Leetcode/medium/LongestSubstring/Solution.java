package Leetcode.medium.LongestSubstring;

import java.util.HashSet;
import java.util.Set;

public class Solution {
    public int lengthOfLongestSubstring77ms(String s) {
        int length = s.length();
        int maxLength = 0;
        Set<Character> chartSet = new HashSet<>();
        int current = 0;

        for (int next = 0; next < length; next++) {
            if (!chartSet.contains(s.charAt(next))) {
                chartSet.add(s.charAt(next));
                maxLength = Math.max(maxLength, next - current + 1);
            } else {
                while (chartSet.contains(s.charAt(next))) {
                    chartSet.remove(s.charAt(current));
                    current++;
                }
                chartSet.add(s.charAt(next));
            }
        }
        return maxLength;
    }

    // 5ms solution
    public int lengthOfLongestSubstring(String s) {
        int[] lastIndex = new int[128];
        int maxLength = 0;
        int current = 0;

        for (int next = 0; next < s.length(); next++) {
            char c = s.charAt(next);
            current = Math.max(current, lastIndex[c]);
            maxLength = Math.max(maxLength, next - current + 1);
            lastIndex[c] = next + 1;
        }

        return maxLength;
    }

    public static void main(String[] args) {
        Solution solution = new Solution();
        int result = solution.lengthOfLongestSubstring("abcbdefg");
        System.out.println("Length of Longest Substring: " + result);
    }
}
