package aoc2026;

import java.util.HashMap;
import java.util.Map;

public class Aoc2602 extends AbstractAoc {
  long part1(String[] in) {
    String ins = "r" + in[0];
    String s = "roygbv";
    long res = 0;
    for (int i = 1; i < ins.length(); i++) {
      int l = s.indexOf(ins.charAt(i - 1));
      int r = s.indexOf(ins.charAt(i));

      if (r > l) {
        res += r - l;
      } else {
        res += (r - l) + 6;
      }
    }

    return res;
  }

  long part2(String[] in) {

    Map<Character, Long> m = new HashMap<>();

    String ss = "r" + in[0];

    for (int i = 1; i < ss.length(); i++) {
      m.merge(ss.charAt(i), 1L, (a, b) -> a + b);
    }

    long res = 0;

    res += 6 * (m.getOrDefault('r', 1L) - 1) + (m.containsKey('r') ? 5 : 0);
    res += 6 * (m.getOrDefault('v', 1L) - 1) + (m.containsKey('v') ? 5 : 0);
    res += 6 * (m.getOrDefault('b', 1L) - 1) + (m.containsKey('b') ? 5 : 0);
    res += 6 * (m.getOrDefault('g', 1L) - 1) + (m.containsKey('g') ? 5 : 0);
    res += 6 * (m.getOrDefault('y', 1L) - 1) + (m.containsKey('y') ? 5 : 0);
    res += 6 * (m.getOrDefault('o', 1L) - 1) + (m.containsKey('o') ? 5 : 0);

    return res;
  }

  public static void main(String[] args) {
    (new Aoc2602()).start();
  }

  @Override
  long getTestExpected1() {
    return 23;
  }

  @Override
  long getTestExpected2() {
    return 102;
  }

  @Override
  String getTestInput() {
    return "roygbvroygbvroygbv";
  }

  @Override
  String getRealInput() {
    return "roygbvroygbvroygbv";
  }
}
