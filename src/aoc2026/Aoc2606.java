package aoc2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.Parse;

public class Aoc2606 extends AbstractAoc {
  long part1(String[] in) {
    Map<Integer, Set<Integer>> m = new HashMap<>();

    for (String s : in) {
      List<Integer> t = Parse.integers(s).stream().map(Math::abs).toList();
      m.putIfAbsent(t.get(0), new HashSet<>());
      m.get(t.get(0)).addAll(t.subList(1, t.size()));
      for (int tt : t.subList(1, t.size())) {
        m.putIfAbsent(tt, new HashSet<>());
        m.get(tt).add(t.get(0));
      }
    }

    ArrayDeque<Integer> q = new ArrayDeque<>();
    Set<Integer> visited = new HashSet<>();
    for (Map.Entry<Integer, Set<Integer>> e : m.entrySet()) {
      if (e.getValue().size() <= 3) {
        q.add(e.getKey());
        visited.add(e.getKey());
      }
    }

    int size = m.size();
    while (size-- > 1) {
      int next = q.poll();
      for (int neigh : m.get(next)) {
        if (!visited.add(neigh)) continue;
        q.add(neigh);
      }
    }

    return q.poll();
  }

  long part2(String[] in) {
    Map<Integer, List<Integer>> m = new HashMap<>();

    for (String s : in) {
      List<Integer> t = Parse.integers(s).stream().map(Math::abs).toList();
      m.putIfAbsent(t.get(0), new ArrayList<>());
      m.get(t.get(0)).addAll(t.subList(1, t.size()));
      for (int tt : t.subList(1, t.size())) {
        m.putIfAbsent(tt, new ArrayList<>());
        m.get(tt).add(t.get(0));
      }
    }
    boolean TEST = in.length < 20;
    int START;
    if (!TEST) {
      START = 2026;
    } else {
      START = 7;
    }

    int[] distances = new int[]{
        distanceTo(START, 1, m),
        distanceTo(START, 2, m),
        distanceTo(START, 3, m)
    };

    Map<Integer, List<Integer>> corners = new HashMap<>();

    for (Map.Entry<Integer, List<Integer>> e : m.entrySet()) {
      if (e.getValue().size() < 3) {
        corners.put(e.getKey(), List.of(
            distanceTo(e.getKey(), 1, m),
            distanceTo(e.getKey(), 2, m),
            distanceTo(e.getKey(), 3, m)
        ));
      }
    }
    int topLeftId = TEST ? 4 : 1635;
    int topRightId = TEST ? 2 : 1254;
    int botLeftId = TEST ? 3 : 756;
    int botRightId = TEST ? 7 : 857;

    Point[][] grid = new Point[TEST ? 3 : 41][TEST ? 3 : 41];
    Set<Integer> visited = new HashSet<>();
    ArrayDeque<Point> q = new ArrayDeque<>();
    q.add(new Point(topLeftId, 0, 0));
    grid[0][0] = q.peek();
    while (!q.isEmpty()) {
//      print(grid);
      Point next = q.poll();
      if (!visited.add(next.id)) continue;
      List<Integer> neighs = m.get(next.id).stream().filter(e -> !visited.contains(e)).toList();
      if (neighs.size() == 1) {
        //todo find out if right or down
        int id1 = neighs.get(0);
        int disparent = distanceTo(next.id, topRightId, m);
        int dismine = distanceTo(id1, topRightId, m);
        if (disparent <= dismine) {
          grid[next.relY + 1][next.relX] = new Point(id1, next.relX, next.relY + 1);
          q.add(grid[next.relY + 1][next.relX]);
        } else {
          grid[next.relY][next.relX + 1] = new Point(id1, next.relX + 1, next.relY);
          q.add(grid[next.relY][next.relX + 1]);
        }
      } else if (neighs.size() == 2) {
        int id1 = neighs.get(0);
        int id2 = neighs.get(1);
        int dist1 = distanceTo(id1, topRightId, m);
        int dist2 = distanceTo(id2, topRightId, m);
        if (dist1 < dist2) {
          grid[next.relY][next.relX + 1] = new Point(id1, next.relX + 1, next.relY);
          grid[next.relY + 1][next.relX] = new Point(id2, next.relX, next.relY + 1);
        } else {
          grid[next.relY + 1][next.relX] = new Point(id1, next.relX, next.relY + 1);
          grid[next.relY][next.relX + 1] = new Point(id2, next.relX + 1, next.relY);
        }
        q.add(grid[next.relY][next.relX + 1]);
        q.add(grid[next.relY + 1][next.relX]);
      } else if (neighs.isEmpty()) {
        continue;
      } else {
        throw new RuntimeException("Unexpected size");
      }
    }

    return 0;
  }

  public static String padLeft(String s, int n) {
    return String.format("%" + n + "s", s);
  }

  //7 to the right + 29 = 36
  //6 to the bottom + 59 + 6 = 65

  void print(Point[][] p) {
    for (int i = 0; i < p.length; i++) {
      for (int j = 0; j < p[0].length; j++) {
        System.out.printf(padLeft(p[i][j] != null ? String.valueOf(p[i][j].id) : "_", 5));
      }
      System.out.println();
    }
    System.out.println();
  }

  static class Point {
    Point left;
    Point up;
    int relX;
    int relY;
    int id;
    int x;
    int y;

    public Point(int id, int relx, int rely) {
      this.id = id;
      this.relX = relx;
      this.relY = rely;
    }

    @Override
    public String toString() {
      return "id: " + id + "\n up: " + (up == null ? "nil" : up.toString()) + "\n right: " + (left == null ? "nil" : left.toString());
    }
  }

  int distanceTo(int from, int to, Map<Integer, List<Integer>> m) {
    ArrayDeque<Integer> q = new ArrayDeque<>();
    Set<Integer> visited = new HashSet<>();
    q.add(from);
    visited.add(from);
    int dist = -1;
    while (true) {
      dist++;
      int size = q.size();
      while (size-- > 0) {
        int next = q.poll();

        if (next == to) return dist;
        for (int neigh : m.get(next)) {
          if (!visited.add(neigh)) continue;
          q.add(neigh);
        }
      }
    }
  }

  public static void main(String[] args) {
    (new Aoc2606()).start();
  }

  @Override
  long getTestExpected1() {
    return 6;
  }

  @Override
  long getTestExpected2() {
    return 0;
  }

  @Override
  String getTestInput() {
    return "7-8\n" +
        "6-9,8\n" +
        "1-4,6\n" +
        "5-7,6,2\n" +
        "9-2,4\n" +
        "3-1\n" +
        "8-3";
  }

  @Override
  String getRealInput() {
    return "7-8\n" +
        "6-9,8\n" +
        "1-4,6\n" +
        "5-7,6,2\n" +
        "9-2,4\n" +
        "3-1\n" +
        "8-3";
  }
}
