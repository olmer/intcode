package aoc2025;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.Parse;

public class Aoc2510 extends AbstractAoc {
  private static final long INF = Long.MAX_VALUE / 4;

  private final Map<List<Integer>, Long> memo = new HashMap<>();

  long part1(String[] in) {
    long r = 0;
    for (String s : in) {
      String[] inp = s.split(" ");
      int len = inp[0].length() - 2;
      boolean[] goal = new boolean[len];
      for (int i = 1; i < inp[0].length() - 1; i++) {
        goal[i - 1] = inp[0].charAt(i) == '#';
      }

      List<List<Integer>> buttons = new ArrayList<>();

      for (int i = 1; i < inp.length - 1; i++) {
        buttons.add(Parse.integers(inp[i]));
      }

      Set<Set<List<Integer>>> allSuitableButtonCombinations = best2(buttons, new HashSet<>(), goal, len, new boolean[len], 0);
      int min = Integer.MAX_VALUE;
      for (Set<List<Integer>> ss : allSuitableButtonCombinations) {
        if (min > ss.size()) min = ss.size();
      }
      r += min;
    }
    return r;
  }

  Set<Set<List<Integer>>> best2(List<List<Integer>> buttons, Set<List<Integer>> visited, boolean[] goal, int len, boolean[] state, int nextIdx) {
    Set<Set<List<Integer>>> res = new HashSet<>();
    if (Arrays.equals(goal, state)) {
      res.add(new HashSet<>(visited));
    }
    for (int i = nextIdx; i < buttons.size(); i++) {
      List<Integer> butt = buttons.get(i);
      if (visited.contains(butt)) continue;

      visited.add(butt);
      for (int but : butt) {
        state[but] = !state[but];
      }

      res.addAll(best2(buttons, visited, goal, len, state, i + 1));

      visited.remove(butt);
      for (int but : butt) {
        state[but] = !state[but];
      }
    }
    return res;
  }

  long part2(String[] in) {
    long r = 0;
    int c = 0;
    for (String s : in) {
      String[] inp = s.split(" ");
      int len = inp[0].length() - 2;

      int[] goal = Parse.integers(inp[inp.length - 1]).stream().mapToInt(Integer::intValue).toArray();

      List<List<Integer>> buttons = new ArrayList<>();

      for (int i = 1; i < inp.length - 1; i++) {
        buttons.add(Parse.integers(inp[i]));
      }
      memo.clear();
      r += solve2(buttons, goal, len);
    }

    return r;
  }

  long solve2(List<List<Integer>> buttons, int[] goal, int len) {
    boolean done = true;
    for (int g : goal) if (g != 0) done = false;
    if (done) return 0;

    List<Integer> key = Arrays.stream(goal).boxed().toList();
    Long cached = memo.get(key);
    if (cached != null) return cached;

    boolean[] parity = new boolean[len];
    for (int i = 0; i < goal.length; i++) {
      if (goal[i] % 2 != 0) {
        parity[i] = true;
      }
    }

    Set<Set<List<Integer>>> allSuitableButtonCombinations = best2(buttons, new HashSet<>(), parity, len, new boolean[len], 0);
    long bestCost = INF;
    for (Set<List<Integer>> buttonCombination : allSuitableButtonCombinations) {
      int[] nextGoal = Arrays.copyOf(goal, goal.length);
      boolean feasible = true;
      for (List<Integer> butt : buttonCombination) {
        for (int but : butt) {
          if (--nextGoal[but] < 0) feasible = false;
        }
      }
      if (!feasible) continue;
      for (int i = 0; i < nextGoal.length; i++) {
        nextGoal[i] /= 2;
      }

      int parityCost = buttonCombination.size();
      long remainingCost = solve2(buttons, nextGoal, len);
      if (remainingCost >= INF) continue;
      bestCost = Math.min(bestCost, parityCost + 2 * remainingCost);
    }

    memo.put(key, bestCost);
    return bestCost;
  }

  public static void main(String[] args) {
    (new Aoc2510()).start();
  }

  @Override
  long getTestExpected1() {
    return 7;
  }

  @Override
  long getTestExpected2() {
    return 33;
  }

  @Override
  String getTestInput() {
    return "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}\n" +
        "[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}\n" +
        "[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}";
  }

  @Override
  String getRealInput() {
    return "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}\n" +
        "[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}\n" +
        "[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}";
  }
}
