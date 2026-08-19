package DSA.DynamicPrograming;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CombinationSum2 {
    public List<List<Integer>> combinationSum2(int[] candidates, int target) {
        Arrays.sort(candidates);
        List<List<Integer>> result = new ArrayList<>();
        backtrack(candidates, target, 0, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(int[] candidates, int remaining, int start,
                           List<Integer> path, List<List<Integer>> result) {
        if (remaining == 0) {
            result.add(new ArrayList<>(path));
            return;
        }
        for (int i = start; i < candidates.length; i++) {
            // Skip duplicates at the same recursion depth
            if (i > start && candidates[i] == candidates[i - 1]) continue;
            // Prune: since array is sorted, no later candidate will work either
            if (candidates[i] > remaining) break;

            path.add(candidates[i]);                                    // 1. choose
            backtrack(candidates, remaining - candidates[i], i + 1, path, result);  // 2. explore
            path.remove(path.size() - 1);                                // 3. un-choose (backtrack)
        }
    }

    public static void main(String[] args) {
        CombinationSum2 sol = new CombinationSum2();
        int[] candidates = {10, 1, 2, 7, 6, 1, 5};
        int target = 8;
        List<List<Integer>> combinations = sol.combinationSum2(candidates, target);
        System.out.println(combinations);
    }
}
