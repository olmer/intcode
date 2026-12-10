package aoc2026;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import tools.MutableGrid;
import tools.Pair;

public class Aoc2609 extends AbstractAoc {
  /*
  # is an obstruction; no traces can pass through this tile.
  . is a damaged trace. A trace clearly was supposed to be here, but you can't tell what shape it needs to be.
  | is a vertical trace. It connects to the tiles above and below it.
  - is a horizontal trace. It connects to its left and right.

    F connects to the tile below it and the tile to the right.
    7 connects to the tile below it and the tile to the left.
    L connects to the tile above it and the tile to the right.
    J connects to the tile above it and the tile to the left.
   */
  Map<Character, Map<MutableGrid.Direction, MutableGrid.Direction>> nextDir = Map.of(
      '|', Map.of(MutableGrid.Direction.N, MutableGrid.Direction.S, MutableGrid.Direction.S, MutableGrid.Direction.N),
      '-', Map.of(MutableGrid.Direction.E, MutableGrid.Direction.W, MutableGrid.Direction.W, MutableGrid.Direction.E),
      'F', Map.of(MutableGrid.Direction.E, MutableGrid.Direction.S, MutableGrid.Direction.S, MutableGrid.Direction.E),
      '7', Map.of(MutableGrid.Direction.W, MutableGrid.Direction.S, MutableGrid.Direction.S, MutableGrid.Direction.W),
      'L', Map.of(MutableGrid.Direction.N, MutableGrid.Direction.E, MutableGrid.Direction.E, MutableGrid.Direction.N),
      'J', Map.of(MutableGrid.Direction.N, MutableGrid.Direction.W, MutableGrid.Direction.W, MutableGrid.Direction.N)
  );
  Map<MutableGrid.Direction, Set<Character>> forceConnectableTo = Map.of(
      MutableGrid.Direction.N, Set.of('|', 'F', '7'),
      MutableGrid.Direction.S, Set.of('|', 'L', 'J'),
      MutableGrid.Direction.W, Set.of('-', 'F', 'L'),
      MutableGrid.Direction.E, Set.of('-', 'J', '7')
  );
  Map<MutableGrid.Direction, Set<Character>> connectableTo = Map.of(
      MutableGrid.Direction.N, Set.of('.', '|', 'F', '7'),
      MutableGrid.Direction.S, Set.of('.', '|', 'L', 'J'),
      MutableGrid.Direction.W, Set.of('.', '-', 'F', 'L'),
      MutableGrid.Direction.E, Set.of('.', '-', 'J', '7')
  );
  Map<MutableGrid.Direction, MutableGrid.Direction> mirror = Map.of(
      MutableGrid.Direction.N, MutableGrid.Direction.S,
      MutableGrid.Direction.S, MutableGrid.Direction.N,
      MutableGrid.Direction.W, MutableGrid.Direction.E,
      MutableGrid.Direction.E, MutableGrid.Direction.W
  );

  long part1(String[] in) {
    MutableGrid grid = new MutableGrid(in);
    boolean changed;
    do {
      changed = false;
      for (int i = 0; i < grid.rows(); i++) {
        for (int j = 0; j < grid.cols(); j++) {
          char cur = grid.get(j, i);
          char poss = possibleShape(new Pair<>(j, i), grid);
          if (cur != poss) {
            grid.set(j, i, poss);
            changed = true;
          }
        }
      }
    } while (changed);

    return cost(grid);
  }

  long cost(MutableGrid grid) {
    long r = 0;
    for (int i = 0; i < grid.rows(); i++) {
      for (int j = 0; j < grid.cols(); j++) {
        long coef = 1 + 1 * i + 1000 * j;
        char c = grid.get(j, i);
        if (c == '|') r += coef * 2;
        if (c == '-') r += coef * 3;
        if (c == 'F') r += coef * 5;
        if (c == '7') r += coef * 7;
        if (c == 'L') r += coef * 11;
        if (c == 'J') r += coef * 13;
      }
    }
    return r;
  }

  char possibleShape(Pair<Integer, Integer> coords, MutableGrid grid) {
    char c = grid.get(coords.getKey(), coords.getValue());
    if (c != '.') return c;
    long top = grid.getValidNeighboursWithCoords(coords.getKey(), coords.getValue(), MutableGrid.Direction.N)
        .stream().filter(n -> connectableTo.get(MutableGrid.Direction.N).contains(n.getKey())).count();
    long bot = grid.getValidNeighboursWithCoords(coords.getKey(), coords.getValue(), MutableGrid.Direction.S)
        .stream().filter(n -> connectableTo.get(MutableGrid.Direction.S).contains(n.getKey())).count();
    long left = grid.getValidNeighboursWithCoords(coords.getKey(), coords.getValue(), MutableGrid.Direction.W)
        .stream().filter(n -> connectableTo.get(MutableGrid.Direction.W).contains(n.getKey())).count();
    long right = grid.getValidNeighboursWithCoords(coords.getKey(), coords.getValue(), MutableGrid.Direction.E)
        .stream().filter(n -> connectableTo.get(MutableGrid.Direction.E).contains(n.getKey())).count();
    long s = top + bot + left + right;
    boolean cTop = grid.getMaybe(coords.getKey(), coords.getValue() - 1).map(e -> forceConnectableTo.get(MutableGrid.Direction.N).contains(e)).orElse(false);
    boolean cBot = grid.getMaybe(coords.getKey(), coords.getValue() + 1).map(e -> forceConnectableTo.get(MutableGrid.Direction.S).contains(e)).orElse(false);
    boolean cLeft = grid.getMaybe(coords.getKey() - 1, coords.getValue()).map(e -> forceConnectableTo.get(MutableGrid.Direction.W).contains(e)).orElse(false);
    boolean cRight = grid.getMaybe(coords.getKey() + 1, coords.getValue()).map(e -> forceConnectableTo.get(MutableGrid.Direction.E).contains(e)).orElse(false);
    if (cTop && cBot) return '|';
    if (cLeft && cRight) return '-';
    if (cTop && cRight) return 'L';
    if (cTop && cLeft) return 'J';
    if (cLeft && cBot) return '7';
    if (cRight && cBot) return 'F';
    if (s > 2) return '.';
    if (top + bot == 2) return '|';
    if (left + right == 2) return '-';
    if (top + right == 2) return 'L';
    if (top + left == 2) return 'J';
    if (left + bot == 2) return '7';
    if (right + bot == 2) return 'F';
    throw new RuntimeException("Hä? " + coords + ": " + c);
    // skip not connectable completely
    // skip wrongly-directed tiles too depending onn direction
  }

  long cost = 0;

  long part2(String[] in) {
    cost = 0;
    MutableGrid grid = new MutableGrid(in);
    boolean changed;
    do {
      changed = false;
      for (int i = 0; i < grid.rows(); i++) {
        for (int j = 0; j < grid.cols(); j++) {
          char cur = grid.get(j, i);
          char poss = possibleShape(new Pair<>(j, i), grid);
          if (cur != poss) {
            grid.set(j, i, poss);
            changed = true;
          }
        }
      }
    } while (changed);

    Set<Pair<Integer, Integer>> visited = new HashSet<>();

    backtrack(MutableGrid.Direction.N, new Pair<>(0, 0), visited, grid);

    return cost;
  }

  boolean gridIsValid(MutableGrid grid) {
    for (int i = 0; i < grid.rows(); i++) {
      for (int j = 0; j < grid.cols(); j++) {
        if (grid.get(j, i) == '.') return false;
      }
    }
    return true;
  }

  long numOfBangs(MutableGrid grid) {
    long r = 0;
    for (int i = 0; i < grid.rows(); i++) {
      for (int j = 0; j < grid.cols(); j++) {
        if (grid.get(j, i) == '#') r++;
      }
    }
    return r;
  }

  boolean backtrack(MutableGrid.Direction prevDir, Pair<Integer, Integer> cur, Set<Pair<Integer, Integer>> visited, MutableGrid grid) {
    if (visited.contains(cur)) {
      if (cur.getKey() == 0 && cur.getValue() == 0) {
        // looped to the beginning, checking if there are no empty tiles
        long numOfBangs = numOfBangs(grid);
        boolean found = grid.cols() * grid.rows() - numOfBangs == visited.size() && gridIsValid(grid);
        if (found) {
          cost = cost(grid);
          System.out.println(grid);
        }
        return found;
      } else {
        // we found a loop but wrong one - aborting
        return false;
      }
    }
    visited.add(cur);
    char curC = grid.get(cur.getKey(), cur.getValue());
    MutableGrid.Direction arrivedFrom = mirror.get(prevDir);
    if (curC == '.') {
      // we need to decide what to do - find valid combinations
      // to do this we need to know where have we came from and what are our neighbors
      // here main backtracking bruteforce is happening
      // we need to add / remove visited and iterate through all possible combinations
      Set<Character> possibleChars = forceConnectableTo.get(prevDir);
      for (char posChar : possibleChars) {
        MutableGrid.Direction nextD = nextDir.get(posChar).get(arrivedFrom);
        Pair<Integer, Integer> next = nextCoord(posChar, arrivedFrom, cur);
        if (!oob(next, grid)) continue;
        grid.set(cur.getKey(), cur.getValue(), posChar);
        boolean nextWasVisited = visited.contains(next);
        boolean nextValid = backtrack(nextD, next, visited, grid);
        grid.set(cur.getKey(), cur.getValue(), '.');
        if (!nextWasVisited) visited.remove(next);
        if (!nextValid) continue;
        return true;
      }
      return false;
    } else {
      // we landed on existing connection - need to follow it.
      if (!forceConnectableTo.get(prevDir).contains(curC)) {
        // not connectable from the previous dif, not valid
        return false;
      } else {
        // decide where to go next
        MutableGrid.Direction nextD = nextDir.get(curC).get(arrivedFrom);
        Pair<Integer, Integer> next = nextCoord(curC, arrivedFrom, cur);
        if (!oob(next, grid)) return false;
        boolean nextWasVisited = visited.contains(next);
        boolean nextValid = backtrack(nextD, next, visited, grid);
        if (!nextWasVisited) visited.remove(next);
        return nextValid;
      }
    }
  }

  Pair<Integer, Integer> nextCoord(char c, MutableGrid.Direction dir, Pair<Integer, Integer> cur) {
    MutableGrid.Direction nextD = nextDir.get(c).get(dir);
    int xoff = 0;
    int yoff = 0;
    if (nextD == MutableGrid.Direction.E) xoff++;
    if (nextD == MutableGrid.Direction.W) xoff--;
    if (nextD == MutableGrid.Direction.S) yoff++;
    if (nextD == MutableGrid.Direction.N) yoff--;
    return new Pair<>(cur.getKey() + xoff, cur.getValue() + yoff);
  }

  boolean oob(Pair<Integer, Integer> p, MutableGrid grid) {
    return p.getKey() >= 0 && p.getKey() < grid.cols() && p.getValue() >= 0 && p.getValue() < grid.rows();
  }

  public static void main(String[] args) {
    (new Aoc2609()).start();
  }

  @Override
  long getTestExpected1() {
    return 0;
  }

  @Override
  long getTestExpected2() {
    return 0;
  }

  @Override
  String getTestInput() {
    return "..........\n" +
        ".|.F..|...\n" +
        "..|....-..\n" +
        "...L.F-..J\n" +
        "L...#...-.\n" +
        ".....-...|\n" +
        "..7#L..|..\n" +
        "|.........\n" +
        "..||..-.-.\n" +
        "..........";
  }

  //  @Override
  String getTestInput1() {
    return "F..7\n" +
        "L..J";
  }

  @Override
  String getRealInput() {
    return "..........\n" +
        ".|.F..|...\n" +
        "..|....-..\n" +
        "...L.F-..J\n" +
        "L...#...-.\n" +
        ".....-...|\n" +
        "..7#L..|..\n" +
        "|.........\n" +
        "..||..-.-.\n" +
        "..........";
  }
}
