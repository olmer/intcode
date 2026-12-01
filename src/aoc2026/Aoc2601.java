package aoc2026;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import tools.Parse;

public class Aoc2601 extends AbstractAoc {
  long part1(String[] in) {
    PriorityQueue<Map.Entry<Long, Long>> q = new PriorityQueue<>((a, b) -> Math.toIntExact(b.getValue() - a.getValue()));

    Map<Long, Long> m = new HashMap<>();

    for (String s : in) {
      long l = Parse.longs(s).getFirst();
      m.put(l, m.getOrDefault(l, 0L) + 1);
    }

    q.addAll(m.entrySet());

    return q.poll().getKey() * q.poll().getKey() * q.poll().getKey();
  }

  long part2(String[] in) {
    PriorityQueue<Map.Entry<Long, Long>> q = new PriorityQueue<>((a, b) -> Math.toIntExact(a.getValue() - b.getValue()));

    Map<Long, Long> m = new HashMap<>();

    for (String s : in) {
      long l = Parse.longs(s).getFirst();
      m.put(l, m.getOrDefault(l, 0L) + 1);
    }

    q.addAll(m.entrySet());

    return q.poll().getKey() * q.poll().getKey() * q.poll().getKey();
  }

  public static void main(String[] args) {
    (new Aoc2601()).start();
  }

  @Override
  long getTestExpected1() {
    return 186276;
  }

  @Override
  long getTestExpected2() {
    return 0;
  }

  @Override
  String getTestInput() {
    return "57\n" +
        "57\n" +
        "55\n" +
        "57\n" +
        "76\n" +
        "78\n" +
        "57\n" +
        "45\n" +
        "43\n" +
        "78\n" +
        "43\n" +
        "76\n" +
        "43\n" +
        "78\n" +
        "57\n" +
        "45\n" +
        "57\n" +
        "76\n" +
        "43\n" +
        "43\n" +
        "76";
  }

  @Override
  String getRealInput() {
    return "57\n" +
        "57\n" +
        "55\n" +
        "57\n" +
        "76\n" +
        "78\n" +
        "57\n" +
        "45\n" +
        "43\n" +
        "78\n" +
        "43\n" +
        "76\n" +
        "43\n" +
        "78\n" +
        "57\n" +
        "45\n" +
        "57\n" +
        "76\n" +
        "43\n" +
        "43\n" +
        "76";
  }
}
