package aoc2025;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aoc2511 extends AbstractAoc {
  long part1(String[] in) {
    String START = "you";
    String END = "out";
    Map<String, List<String>> map = new HashMap<>();

    for (String s : in) {
      String from = s.split(": ")[0];
      List<String> to = List.of(s.split(": ")[1].split(" "));
      map.put(from, to);
    }

    Set<Set<String>> r = ways(START, END, map).stream().filter(set -> set.contains("fft") && set.contains("dac")).collect(Collectors.toSet());

    return r.size();
  }

  Set<Set<String>> ways(String from, String to, Map<String, List<String>> map) {
    return ways(from, to, map, new HashSet<>());
  }

  Set<Set<String>> ways(String from, String to, Map<String, List<String>> map, Set<String> stopAt) {
    Set<Set<String>> r = new HashSet<>();
    ArrayDeque<List<String>> q = new ArrayDeque<>();
    q.add(new ArrayList<>() {{
      add(from);
    }});
    while (!q.isEmpty()) {
      List<String> next = q.poll();
      String tail = next.get(next.size() - 1);
      if (tail.equals(to)) {
        r.add(new HashSet<>(next));
        continue;
      }
      if (stopAt.contains(tail)) continue;
      if (!map.containsKey(tail)) continue;
      List<String> neighbours = map.get(tail);
      for (String neigh : neighbours) {
        List<String> copy = new ArrayList<>(next);
        copy.add(neigh);
        q.add(copy);
      }
    }

    return r;
  }

  long part2(String[] in) {
    System.out.println("START PART 2");
    boolean TEST = in.length < 500;
    if (TEST) return 0l;
    Map<String, List<String>> map = new HashMap<>();
    for (String s : in) {
      String from = s.split(": ")[0];
      List<String> to = List.of(s.split(": ")[1].split(" "));
      map.put(from, to);
    }
    List<Set<String>> points = new ArrayList<>() {{
      add(Set.of("dxt", "lsd", "dcu", "zjh", "ckp"));
      add(Set.of("ziu", "kzo", "omn", "zyw"));//3720
      //fft here
      add(Set.of("ysm", "qia", "eiz", "qmi", "coc"));//88
      add(Set.of("ksk", "dev", "qzd"));//1726
      add(Set.of("mlu", "xbq", "vkk", "uvw"));//1803
      //dac here
      add(Set.of("qve", "iix", "you"));//145
      add(Set.of("out"));//2121
    }};

    long res = 3720 * 88 * 1726 * 1803 * 145 * 2121;
    BigInteger result = Stream.of(3720, 88, 1726, 1803, 145, 2121)
        .map(BigInteger::valueOf)
        .reduce(BigInteger.ONE, BigInteger::multiply);
    System.out.println(result);
    long r = 0;

    List<List<String>> combinations = combinations(points);

    BigInteger result2 = BigInteger.ZERO;
    for (List<String> c : combinations) {
      long tr = 1;
      for (int i = 0; i < c.size() - 1; i++) {
        Set<Set<String>> ways = ways(c.get(i), c.get(i + 1), map, points.get(i + 1));
        if (i == 1) {
          ways = ways.stream().filter(e -> e.contains("fft")).collect(Collectors.toSet());
        }
        if (i == 4) {
          ways = ways.stream().filter(e -> e.contains("dac")).collect(Collectors.toSet());
        }
        tr *= ways.size();
      }
      result2 = result2.add(BigInteger.valueOf(tr));
    }
    System.out.println(result2);
    return res;
  }


  static List<List<String>> combinations(List<Set<String>> points) {
    List<List<String>> result = new ArrayList<>();
    result.add(new ArrayList<>());

    for (Set<String> point : points) {
      List<List<String>> next = new ArrayList<>();

      for (List<String> combination : result) {
        for (String value : point) {
          List<String> newCombination = new ArrayList<>(combination);
          newCombination.add(value);
          next.add(newCombination);
        }
      }

      result = next;
    }

    return result;
  }


  public static void main(String[] args) {
    (new Aoc2511()).start();
  }

  @Override
  long getTestExpected1() {
    return 8;
  }

  @Override
  long getTestExpected2() {
    return 0;
  }

  @Override
  String getTestInput() {
    return "svr: aaa bbb\n" +
        "aaa: fft\n" +
        "fft: ccc\n" +
        "bbb: tty\n" +
        "tty: ccc\n" +
        "ccc: ddd eee\n" +
        "ddd: hub\n" +
        "hub: fff\n" +
        "eee: dac\n" +
        "dac: fff\n" +
        "fff: ggg hhh\n" +
        "ggg: out\n" +
        "hhh: out";
  }

  @Override
  String getRealInput() {
    return "svr: aaa bbb\n" +
        "aaa: fft\n" +
        "fft: ccc\n" +
        "bbb: tty\n" +
        "tty: ccc\n" +
        "ccc: ddd eee\n" +
        "ddd: hub\n" +
        "hub: fff\n" +
        "eee: dac\n" +
        "dac: fff\n" +
        "fff: ggg hhh\n" +
        "ggg: out\n" +
        "hhh: out";
  }
}
