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
    return "...F....#..........#........F.....#......-....F...............-.....F.F.#.7...........-.#....#..7.....-.7...7...-.-......##..#..#...........\n" +
        "..|.|.F...|.-7|..|....-...||.F-J..7..-....J.7..F..L-.7FJ..-.|L.|..||..J......||.F.L.-.....F..F...||..F.-...-..--.7.-.||...........F.F.7.||.|\n" +
        "...JL..........|L.F..7..L........F.#....L7...L.L....-...-...............F-.|.....#......J|..7.......|.7..|..#F...|...J...JL7F.L7F....#L.....\n" +
        "......--.|..F.L............F..|.7.-......|L...7...L-.-.7F.|.JL......#.-...#..||....-.-....|..J.-.F-....|..F...L...FJ..L..--..#......7.7..||.\n" +
        "L..7#.......JL....J....L....7#.....JF7F...#.J..J.....7F..#.L...F.J.-...-..........F.....|.......7....L-.F..#.....7..7|.....-J...7.-..|.....|\n" +
        "..JL....J|F...#.L.....-...F....L.-......J|....#..7..|..7..J..F.|F...|F..|.|..-...#.-7.|...-7.-7#.F..7.....-..F..JL.7L.L...L.7....J..-...|...\n" +
        "....L.......|L....J.LJ#.7....-..-..L-.....|....L.|..|.#.F...L.#..F....7|.|....F.7#..|..F.-........L...F-7..7L...F.#...--...-..L7..L-..-...||\n" +
        "..#..|.J|F....J....L...#..#F...#..#..7..7F..-.|.J....|.......7..#..7L.....J....F...|..|...7...7.FJ..F7...F7...F....J.....F....7.|.F..L..J.J|\n" +
        "#..#..#...|F........J|..J..L...F.L7.......-..F.|..|.|.L...F--....-..--7F.-...7..#...||.|............J.J....7F...L-..LJ.J...|...|...F.-.-...J\n" +
        "....J.7......FJF7..L..L...L7|...7..F.||.......7..7.....J.7....||..|..#...---...L...L.|..|.7F.......F.-..JL..L7.J......--..||.J|LJF..7...-.-.\n" +
        "L.|.-.|F7.-...-...-.--..........J..L......L.-..|....|LJ...7......|.|.-.F...-..|...L........|...7.|....-.F..|....J.L7|#.............-....-..J\n" +
        ".J.-.....|..-...L..-...|#F-.J.7.-7..|...7..F.JL..7.|..-.##..J.--..|.-...F.#.7..L...FJ|.|..7..|....J...-..||.L7F-...J...7.J|...L.....7.L..-..\n" +
        "L......7|......L.-..-.7...7..-.F..7...--..|L......|..F.##....J....|#.7|..........|....|.|..F...7....-J.....L......J.7...F...|F.F...|........\n" +
        "..-..7....-J.J|....|F..F.#..#....-.F....#|.....|F7..|..7..F.F.|.L....L..--.|.F..7.-......L..7.#..-.7.....|...L.7......-..F...|...L-.F.....7#\n" +
        ".......F.7......-.-..-7....L.|F...7.L.7L..-...7...F..JF..7.F........|.7...7...7..#..L..-....JL.......LJL..7.|.-..F.|.-..7...|.|......L.-J...\n" +
        ".7..F7..#....F.........|.|..|...J.......L..F...L..........|...-.L.L7...|.7......-.............F..#.7.7...-..|..7....J..-.|........F-..F....J\n" +
        "..#...JF..-.#....L.LJ.J....JL.#...7.J.7|.-J..L-.F.|...JL.F.|...#......J.#.L...7..JF.L-...7.....-7.J.F.L...F..F7|.F....#.....-....#.7...7L...\n" +
        "...F....--...-.#.......F..L.FJ.J.#......J........#........-.....L..FJ..L.J......-..F...-..J..7F..L.|....|...L........7..L..L...|..F...#....J\n" +
        "..|....#..L-..|.7..F..J.......L.|...|......|.|....-...||....-..J.J|...L.7..LJ..-7L....7F-..7........|.-.|.7.-7..F7.7..J...|..J..||...J.J..F.\n" +
        "#|||..7........|..|...F7.|.|.....JL...F.J||.....|L...F..|.-..-.FJ...J#....F-.#.....-.-....|..7.J.L7......F....-7....|...F.J.-.7.......L.....\n" +
        ".....|..-7...||.....7L.....J|F.....F7........-.7.FJ.#.......-..........-....|F.L.|..#..|....7...J..||..7|.#|.#..|L.FJL-7...F....FJ..J..J..|.\n" +
        "..7..|......L...-JL...#.F....L..-.....#.|.L.7F7....L...F...J..FJ....|...|.....-.7..L.|....F...|..|...F.J.L...F..........#FJ.7F........L..J..\n" +
        "...L...J.-.7........7....#..L-....#F.#...|..L..J.#.-7.J..F7..||.-J....J|.L...F.#.F..|..|.J........|#|...|.J..L7....-J..7F..-.....|..7..|..J.\n" +
        "L.-.|.|...#.J.J..#...7L7...F.....-..|...........L.F........L........|.-..-....|.J.7..|.|F.-.L--.-7....|.|L..|..|L........7.-.|....L.|..J.--.\n" +
        ".-...|.......-....J.#.....-..J.7..|..|F.#..#F....J|.|..J#|..J.J|.||..|.-..||..|L....#..|.#...F.#F.FJ|..|.F.-J..L..L..-..7.F.|..|.J.J.J.....#\n" +
        "....|.-..7..L..|.....J...J....#.|...|....#F...-7.F........|..-...|..|.J...............LJL.L..|.7.7L7..|||.#..#..-..|...|.|...|L..-....L.-...\n" +
        "F7#..#.....L.F..7#..-7..#....|.........F...|.-..|.....J.7..#..JLJ......J......||.J.-.....J......F....|...|....#F....J.#...L7......F.#L...F..\n" +
        "...J.....-J.J.....7..|.-.L...|L....7......7|.-...#L.7.......L..-..|..L..J..J..L.F.....LJF....|L7.7....J.|.|.-...F.|F.........F.L...#...|..L.\n" +
        "..J..L-....L.#...7.J....L..LJ..-.L7.|.7.....7.7.|..#.F-.||.|..7.....|.--.J..--...F..-....-..7..J#||...FJ.|...7...F..-...|.L.|.F...7F.|...L..\n" +
        "L..J.....#.7L.....-..F...F..-.-....J.F........|..|.....#.......L.|.|..F7#..F7.-J......F....F..L......J..|.|L..-.L.....FJ.....|.FJ...7L......\n" +
        ".-...-.-..#..L.F7F.#L.F...F-..........-7...F.|....-.-...J.|L.L....J.J.....|.....L.F.J...JL..#..J..|.7..J..|......-.F.#..-..-J.J..J.....J..F.\n" +
        "...F...............-.#..FJ..F.F..7.-.#..L.F.|....7....L.F..7...L--....|.J....-.L.....7#....|.J..F.|.....|..L-7.J#.....J.7....F.F...-..F-.-.|\n" +
        "F...#..#L-...|..|...|.....#L..J.J.....L7.....F..7.L.|....#...7#....|.F..........#..F7..#F.|.|.-.....7....F....#...L..-.-...#..L..L-..#......\n" +
        "..-J..-....-......7|.J|.....F-.....JFJ..L...7....|.....L-..F7...|...|...F....|.|.7....L..........J|....||..7.--..7F...-..-..7..#....L.|..JL.\n" +
        ".-...F.7F.7..L.JL.|....-.7|L.....L...#.7..L7..7..|.7|.7.-JL.|.L7.|..|#|.|||.....|.#....J|.|.L7..|...7||...J....7|.||.-.F...|....-.7..L......\n" +
        "L..F..#..#L......7..7.F.-...-.FJL...|.7.|....7......|F.|...F.....||..F...|...|.....J|.|..|..7..F..F..|.||..--.#L...|..|..7F.F.F-..JFJ..-..-.\n" +
        ".....J..F....-.|#.-........#..L-..F...L..|..#.|.|#.|..#.....#.J....J|...|.|.J.L...L....J#..#.|..7.....|..|...-..#.JL...F...F.........J..#..#\n" +
        "..#F.....L.|.......JF.LJ...7...7...L.-.....F.J.L..J..L.L7..|....FJ#..F.L...#.J.-....F....--.J..F...-.L..7L.|........F....--..-.||.|.7.......\n" +
        "|...|.........L.L-.......F7.L-7..-J.....|.......#...|..#..L.|LJF..-...#..J.........LJ.L.F.....L.#...J..J....J..7|.|........-J...........J.FJ\n" +
        "..L..F.|...L.F.J..-.7F.|..........-.||...JF.|....#......L..........7.-.|..FJ|.F........J.7F..L-7..|..L..F..7..|..|.F-.-.|F--....||...JL.....\n" +
        ".L.J..LJ..L-....L..F....#.JL.||..-.7...7...-.#.......-J|....-..|....F.|.J..#......J.7#..F...-..||F..L.#.J...L..LJL.....7...--..F..L......J..\n" +
        "|.7..-...#...-......#.7F-....L......#...J......J.L...-.L...F....#|...L.F..L..||....F.......|F.....#L..7...JL..7.....-.-...-..--..J....7...L7\n" +
        "L.L...#.7...JF.F7.7L-....7.#....-.--.|..--.|.-.....L....F.J.F.7....|....-..J.|......F.F.|L7..7..L....F...--.......|..-...L..F..#.......F....\n" +
        ".....L.J.L7............7|.J.-J|...-.J|....F.|.J.#.F.FJFJ...L.#.7|...F.JF7L...|....|..F.L....7.|F.-..J...--..F7|..|.J..F7F.-...J...L.7F..L.-.\n" +
        "...-..-......|F.-..L..J..F.L.....-....L.F.|F.L-..J.......-....7...7|.-.......J|F.#..|.-..|......7....|.-...-.....|F.J.......J..J...-..F.-...\n" +
        "#L...-..F...|..F.......-....--.--..-7....#..#...J.......L....7..F...7......|....#.J|.7..|..LJ..#...J....#F......|..-.-.-.JF...F.7.J......7..\n" +
        "..7..--..|....L.#|F.....-.F-.....F..|.-.7..F.........7.7..|.-.F...|F..|..L...JF.-...#.|..||..L.......LJ...|.......F7F...-..-...F...L...|..L.\n" +
        "L7..|.-.|.-..7......|F.........-..FJ.-...J|..F.7L.F-.|#L.|...7|..|..F.....J|...7..L..J.F....|.-.LJ..F..F-..7F-...L..J#.J.J..L.7.-.....L....7\n" +
        "..F-.....#..J..-.-.|....--.L.|...J.........|..F.........7...F....||L..7FJ.....#.|L.|.7L.|.7..L.....7.#..#.7|...F.--..#..L...--.#..#L.F.-...J\n" +
        ".7....J......|..#.7.J.....#...--..-.-.JL..7.F..#..F..7.7|....7|.....#.....L.7F.......L....|.L....-.....-.-.LJ.L.F..-...L..-...F..|.7.....F..\n" +
        "#.J.-..J....J......#..7..|.......-.-..........7.7...F.|....7.J.7#..|..F..|.-...7F.|.J..-...J.7.7..7F.|..F--.......7.-........J.LJL..JF.7|.F.\n" +
        "...F..-...-7..7|..L....F..JF..7#F.#..7L..JF......L7..7.|.|.............|..L---.|.#......F.F......F..7L.L...L...L.||L-..-.F..-.....F...#....7\n" +
        ".......F.J#........|..|..-................L...-.....#.J....F.F..7.#...-.|.......L...|.-J.|.L..-.#..F......L..........JF.J|...L.L7....L.L...|\n" +
        "F..-....#...7L.7.....7.#...7.....|L....L.L.F.|F....7....-7..L.FJ.L..7..F..L.#F...J#L......J..L.......L.......7......|F......J......J..L-....\n" +
        "L...7.F...L.L.#..F.L..L..L.L.|..7....7F...|.....-....L..-....7..|.JF.|..#.....|.L.....J.7.-JL-J..F.-J..F---...J..-....#|L..7.....-..#.....||\n" +
        "..-..L..J...........F7.7....7..J.7F....L..|F.7.7.--.7.7.7...|..........|....7....|.7...F......7.-.#..|.L-.-.....-.J..L......|.J.J.....L..7..\n" +
        "L...-.7...F.J.||.-.J.|..|.J#....#...7.7.....#...L..7...-.|L.|L.FJ|...#.JL.7...F...F..7LJ#F7.--....-........F..|L.7....J.|L.|........|..-J.-.\n" +
        "...7...|...F.L.L....J..L.#..F....-......|.|L.||.7...#.........7.......-..-.....L.7L.....-.......|..F.F.7F..|L.....|L.L-...#L.......#.F.....J\n" +
        "|....|L..7....F.F.|..J.F-..|..7.J..--...L......#..-7...|...|.7.#L.F.JF..F..7....-...F-.F.....|.J.J....#...|...JL.......7....L...-.....-.-...\n" +
        "|F..7...J..#F......JL....F7....F.|.-...7...J..-.....J...J.....|..#.....L.|....--.FJ...-J#L-.F.....-..-.-.....L....|...7......F.....-...7....\n" +
        "L..J.--..7L....L-J...J.F.|....7.L...7#..JL......|||F..-...J.|..J..-.....7.|..-.-J.......#..J.#.-.-....-...L.F..L.#|F-....7...JF.F.F7L.#L...7\n" +
        "....#..-...7..#.....-.J.-.F.|.....-....F...-...J....L..-.F......JL.F.....J.-....F--..F......|...#.7L.F.LJ....F..7....-7|.....-.#.....7..#...\n" +
        "..7...F..FJ..-7.7.7....#........L..7.JF.F.F7.7..#F.F.-..#.|.J#.|.....J|.7....-.....7...F7F...L........|...-....|.J..F....F.F..-.|..-..|..7..\n" +
        "..J.7..#....F..7.|.J.....L--..-..-..|..#.L....|.-...F.-..JL......-..#......J..|.7.J.J#|...7.L...F--.-....-...........#..7......J..F..-.L..-.\n" +
        "L.......#..F.|...J#....-.......-..-..L-.J......F.-.-...-J...-.L..7.|.....|..F..F.........F....#L.......7..7L7....L..F....JF..-.-.L..-.......\n" +
        "..7...J.....#.......|.|..|L..-7..F..7..7...7.--.#..-.JF......7......L7..J.F.....#..-.7.J|.#.J##....-.-..L7.....J.....L.J........-.-...|.#.J#\n" +
        "L....-.--.|...-...|.||......L...L.....#L....--.F.JF.7..L.....|.LJ.7.-....J.7F..7.7..#....|..F...L--...J..J#..LJ..F..7...|F--..L-.-.#......F.\n" +
        "..|F..-....L.-...7..|..F.F..7L.-..F7.7F-......LJ...7..#...|..........-J.-..J.7..J....F....||..JF.-.....-...7....7.....#L........7....L--....\n" +
        "....|L....7.-..F7.-..#..|.-.....-....L..........|..J#....J..JL.|...7......-.F.......|.|.7F.....J#.--.7F.7F...J.7..--.#.7.J..-.7.J..J........\n" +
        "#|.|....L...........L7.7.-.....-.-..7.-..JF.|....7.-...J...-..7..F.J|..F...J..F..7...|..|.7.-.F-.J..7..7..--..#.F...L............F....7.7..#\n" +
        "...J||||....7....7||.J#L.-..J#....-J...-...-.F.L....F....F..7#.7.....7F.F...-...J......J.7.-7|..-.JF.L..L.-.7L7...|..F7F....L..7..#L.|...7..\n" +
        ".--........J.7..7.....#...7#....-...-.L..J............-...L..-7.L7...|.#...#...-..#..-....#...7..--...F....#.....L.#.J.L..F..-..--....F.7..|\n" +
        "#...--..-J..7....|..7.F.L...J.-.-7#F...J..J.J...J|.|.-..J|.........7|.J..LJ.....J..-..#|.F......-..-J........#.-..-...|.7...7.....7F...#|..J\n" +
        "....-.J.F....L.JL....|.-.-.--.......L.-.--.F...7......F7.....L.L..7....J..#L.7....-.........-.....F....JF.-...J..-.7.........J#L.#....F.....\n" +
        "...F......JL.....F..7.-...-..L.#L.-..-.-....L.-..F.--...L..JL...#|.|.|.-....#.--....J......-....J|..-....F...F.L....L..-.|.......7L.LJ..L..J\n" +
        ".|..#F.L.L..F..J..||...7.7F7..F...#F-...-.F.7..#.......L..F....L.|L...L7.-...7..#L-..JF.....L......J..-.-.LJ..|.7..L......F.F.-.-....7...-..\n" +
        "...J....-.......7#L.#.J.......JL......#..#.....F.|.F.-..7F.#..-.J.F7.7..L.7L....--.-....-.J.....J...J..7..#..#......#.J..L...F...#L.7..F....\n" +
        ".-.........-.-.F.......L...F...7..F.......J..J.JF.|....J..-.-..-....J.J..#.7..-7.-...-...-..-..-..|...#.......|L........--.L...-J..#|...#F7#\n" +
        "..-.-J#.7...-.J.....L...7.L......L..|.L.|..J|....#|........-.-..-.J..#....7L...L...7..J...-...-.-JL.7#..#.J.FJ..-.---..|......L....-..-.....\n" +
        "F7..F..7...F...-.7F-..L..J..|#.7|.........L..|..F.....-..--.7.7....J.7L..|......7......|.7F.F......7...........7......#|.7..|L7.|F-.7...-...\n" +
        "......J...-.|.F.........7......L..-..L...F.LJ.J..F.....-.......|..|.-.....|..7.J...|..J.#.|.|.J.LJ#..7.7F.JF.-...F7.J...F..........7..F...L7\n" +
        "L..F..--...7...7|F...7.#....F.J.7...7.-.|....-.LJ..|......F.#...L....#L....F7...|..|.-...J...L.|.....||L.......7....--.|...|F--.|.|.7..F.L..\n" +
        ".7L..J..-..L-.-.....7....|...#...L...J...L7|..|..FJ..F.L.-.|.....J..L..-..F..-.........J.F..J.J...F...|...L.7....-.-..-........#...F.|..F..7\n" +
        "||....J..F...7..F-....FJ..F-.-..J.......L.......L..7..L...-J..L.L.#..JL..J......|L...J..L.#..J..#....L..-7..|..L....7F7...-..-..JL..-...|F-J\n" +
        ".|.-.......|#.|L.....7...7..7.......7L....7|.-.#....-..|....7....L..|.....FJ.F..|......L......J#....-.....J...-..7|.|..||L..-..JF..F........\n" +
        "|...-.--.-.|.......-..FJ..F7.....JL.....7..|.7..J.J...J.--...#....L..|L.....|..|....|F..F..F.....L.F.--.....L.---.....|.....7.7..#..L...7.7.\n" +
        "...-...7..-...|..F...F.#...|#...-7...7L...#...F..-.J.J....LJF.7.7..........|..L.|F....7.....-.L7....#.-J.--........J...|L..|....---...L..J.|\n" +
        "#.7#F.#..F...L.#...J..F.||..........J..-.-..7|..L.-.-.......|F....F.F...7.|.F..7....|..#.7#..##L..-.....|..-.-..J.#.7#|......|.......L.-....\n" +
        ".......J..-7......7.-....L..L.-.|F.F.F7...F.|.......-.F.J.|..|#..|...-.J.....L....|...-7......#...-.-..L..-...L..L.....--.||.||.7|..L.F.7.LJ\n" +
        ".-.F....J#....LJL.......L.....-J.J...J..#L.....L...F.#.7...L...-J.-.F....|L7#.7..........|.-....L7....|......L..|.....#..#.....F...|........\n" +
        "F.....J#....-..........L....F-.7F.-7...-..#..F7...F...F...|..J...7...F7#.........-..LJ.7....L.-.....|....JF..--..|.JF...L.|L..L.##L....J..-J\n" +
        ".7.........--.L7L.|..J.-7.....#..F......-J..-....|.-.L.....|..#...J|...7L..#.F-...JL.....L...-.-.L.|...L...L...#......-..JL....-7..#|L......\n" +
        "..|..L.7.....F.....|.....7.7...-..|.7L-7F.|F.F.......7F..7|.J......J.|...J..J....--7.|F.|...L.---....F7..-...7L.-...J...#..7...-.|.7...F....\n" +
        "....F......#||.-.F..#.7...J..#..-........L....#L7.J..J.7.....-.J.--..||#..F..J..#......7|....7...J..L.....|.7..-.F...-.........--...L....-.#\n" +
        "FJF..7.7|F.-..L....J.7...#..-.-....--7..-.F..J.7....7.-....L....#..|....#...7.J..L-.L.F....J.|.-..F...|....7..-...7.L....JL.-....F.#......L.\n" +
        "....#...J.F.F...7..FJ..--....-....JF..-.......J....-....L.F..|F....J.L....LJ..-7|......##|....F......|.L-.7..-.J.-....F......-...JF......|..\n" +
        "...J..-..|...........7...-....--.-.J.-..J....|F.L.-....J....7...L--..7.7.|...#..L..F.......-.J....F7.....F.|..7.....7#L..-.........|F7L.J..#\n" +
        "|.J#L..7...|....L.......-..-......-...F-..#F...7.7.7.L.-..-...7|..#.7.....L-7.....J...FJ.7L.F..|.J..L.L...#..7......|.....F..F.|.-.J|L....-.\n" +
        "..7.......#........7.7|L.LJ.7.F-.-..7...7.....F.|.......7..-.F.....#...||....|F..-.J....#.........J......-.F.L--J.JL.|||.|.7..-.L.......-..J\n" +
        "L-...F..7..7....F....|.....J|.....L....J.--.--.#..|L..L7.-..J...|F..7.|....F7..#L.-.7..J.7.LJ|#|.L.--.|.-.J|L.......#.....F.......-.-.#..#..\n" +
        "...7L.LJ.-..L.....||..JL..F.....|....-7....#........J...#.7#.7|...F....|.|...||....F....|.......|F7..L.L.......-7.7..JL7.J.-7.L-.....#......\n" +
        ".L......#.J..J...J..J#..-..|.7.-..J.7..|||.7..7...J.F-.|........7|..|.|....|...||.L...|...|L..L.|..J|....---..L.....-...|...J|....J.....7.|.\n" +
        "......|..J..7.J#L.J.......7..........J......F..L......7||..-...-J....|......7F.........LJ........J...L......#L..|L..-......L..|.L......J.J.|\n" +
        "F.J..|..J...J|...F7.-..JL....|.-.----..-.F.#.-.....F.F....F.F....|....|.J......||F..--7....JL7.7...#.7F...7.-..#.-.-.7FJ.....|...J...#..#..|\n" +
        "...............7...#..-....-.........J........F...J....|...|......#..F.......F..||.#....F....|#..#......-....-..7...........J.J..#|.........\n" +
        "F.L...F.||..|F-..7L...--....7...7F.F-..||.|.||..||.J...|.|..|.|.|.F.||.7|.J...FJ|....|...L.....J....|..7..L.#........-........F--....F.F-...\n" +
        ".L-.|..#..7..L.....F.|..-.-..F.J.....LJ||.....||...7.L7.|.|..|.....|.......|||L...#LJ.|...J...L...|..|..L..-.....-.-..-.--.J.|...-.F..|....J\n" +
        ".....|L.L-.F.#..##..L..-...F-....|..L7...|.||...|........L.#..|.J|..J..|....J..J.|.....J.L..L.FJ...|...|.-..L-.L-...-..-...-...L-.L..J....-.\n" +
        "#..L...J..F.L.#...7.7....-.|.-.F...L7.......|L.||.J...|.|......#.....#..|...-J..|.|.....J....|...|F...7...7.7.7...--.7...--.F..-.J..F.#.-.-.\n" +
        ".-..-.|.......-.L.L...F.-...L.F...J..|FJ......F.|..J.J...L7L..L...|..-...#....7|.|..F..L.J.J|.J....7.7...F.#........7........LJ.7....L......\n" +
        ".-.-..J..L.-.......-.7.F.........|#.......|..|........|.7#L7.-......F....7...#......|#..-....F..-...|..#....-.L7F-.-...L...F........7..F-.-.\n" +
        "#......#....-.#..F7.7.J...7.7F.L...#F.-J.#.J.|#F..|...........L...J..7.7..#.L....|.....|.J.7#.7..-.F.F.....|..#...7...L.-.-..J..F.J#L.L..7..\n" +
        "........---....-........-....J#......F-...7.J..|F....|.|F-7......|....#......7F...#.J.F.|.7.-.||#......-.....-.-...JL..7.7.7..F-.......-J.J|\n" +
        ".F7...-J.7..--..-.---.|...7L...L.|......L...F.J..|..F..|.#...F-.....L..J.J.FJ......-...#...7........||.7|.-7..-..-........J..|......JF-...-.\n" +
        "|......F.|....-..#...J.--...J|L...|.J#....||...J..FJ..J.J..|...7|.F...L......JF.7.|......L..J#..J|....7.|.7|...#..-.-.......#.-........#F..7\n" +
        "|.L..#..#...--.7..J...7..F.|....F.....7|.L...L7..||.-..#.JF...F..J...-.-...|...#...J#F.....#...L..|.|#.J....F.L.JF......JF......7.F..7....J|\n" +
        "....J.7.......#.....7|...|...7|..F.F.F.....F...J...|.....F.....##.-...F.....|...F.....F7.....-7.J..|..-.J.F..|.7..|L........-..J....#..--..J\n" +
        ".F...J.....-...7L.....F....-7..F..F.|...L...............7.#|F...F......L..F....J..-7F..L..|.-.....|..L-..J....J.L.|.-.|..7.|FJ.-..7......-..\n" +
        "...L..|F...-.LJL..F7.|.-7F....|.7..#.7.|......--.J#.J#L..|...|F..7||.|...#...L...-....|..|...-.F.|..J.-J..|....|..|.-..F.......FJ..-7F....F.\n" +
        ".-J.-.LJL.........J.J.#........F..-.F...|L.L.......#......L...J........-J..-J..L...7|.......|...#.|..J.....7.7|......||..7|..7#..J#.....7..#\n" +
        "F....F7.7..L..7.J....J....L.L..L7..|...|.F-....|.7...L...-.J......--.|L.7....J..#..J.F..|#L7.L.L.|.......|#.|...FJL....-...J|...|F..F7.7..F.\n" +
        "L...J|.|..F..J......F..FJ..-..-..|..|.#.....-.F....F-..F..F..-7F7...|.7..#..L.J.....J.-.L.....J....F.L.....|....L.......-...|.J.J.F...|..J..\n" +
        "..F......|...7F.L.....F.#...7..L.......7.J.F.-.F.F...FJ.7...L......|.#..-..7.7.7.7.|..-J.J..|...#LJ..7...F..F7|L....F....J||.....||F......J.\n" +
        ".F..J..|L.F7#...-J.J.......#.|.F.||.L7....|.-...#......F.F....LJ.F..L.|..L7..|..7...|......J..J#......7.|.7|....J..-...L-....F...L..-.JL-...\n" +
        "..#F7.-......-....#..F..JF....|.....7....|.#..L....|.-..#.-..#.....|.J........|#..||.|#L.|..L....F.F...|....L......7.....-7.-.|.F.#.-.....-.\n" +
        "F......#....-.7.J...F...-.||.J.J.|.F.L.F..J......L-....J....L..|.F..L....L...7..|...|.....#...-.L..|#.7L.-...J....J|.|..-.|L.#...|......-.-.\n" +
        ".-..F....7.7.7....|F.#L-...|..-...|...J.F..J.J|.F..#.--...7.7F....F..J..L.L-.....|.|..-.#F.|...-.....-....|.JF..L.....F..J.7......L....-...#\n" +
        "..#L...LJ.......JL......7|...L.7...FJ.-..........7...F.F......|.|...........L--.L...|...F.|.7L...|.J|...F.....F....|.L.L....7....L..F...F7..\n" +
        ".L..-.J.....7F....-7...7.L.#F.#..#L.#F..7L....F....-7.....|..J......LJ....7....L...|..7.L..-....F.|....J..F.|....||.L.....L.......7F....J.-J\n" +
        "|.7....|F-.|....F....|.........J...F..F...-J.#...#.-.|.|.-....|L7#.7..F..J.-.7..-J...J|...7....|.7.L7.F....L.F.|...L..-7....#|.7L7.J#.J#....\n" +
        ".......|....F..|..7....L...|.7F..-...F.|.7....-.|...-.....F-......#.||..F.....|L.......FJ#|..|...||..|..F...-.|.||...L7..L.F.........#.7..||\n" +
        "|.F...L...|.|F...-....-..|..F..|...7L.#.|.|..|.7.JF...-....-....-..J...L...L.#L.-.||..F.......|.J.....#...F7.7.....|....F.7.7..#..-7......||\n" +
        ".|......7.....L.L.7F.F.|...|.....-.......|.........#...........7#F...|L.-.-.#....#.J#..#L-...|.L..-.--..||....|...7.|L.....#..F..|#.7.7F....\n" +
        "L..7|......JF.........|..#L.#|....F7..F.|...-.-.|.F.#|.F..L.7.7.7.-.#....F..-.L......|L...L..J|..L...7.7..|.||.|...|..|F.....|.F7L..J...L7.J\n" +
        "......-.L-.....F7....#.-......|.....-J...F...-7...|..........#..|#...-.||.L..-..F...J..F.|..-......--...|L.L..|...7.F......J|.|....L.L.7....\n" +
        "....L..|....-.....|F..-..JF.F...|.L....F..L.-..F...F-.L.F.J..-7.....7.......--...-.L..L...L....F-.|.............7.....J|.L..L..|#L.#..F.L.7.\n" +
        "#LJL......J...L.F......F.F..|....L...|#L.....-....|........7...L.J.-.|F.J.....J.....7..7F..-.|...7...J..#.---7.F.....|..|...........#..#..J|\n" +
        "..-.-.F..|..L-.|.....F....F....#|.J......|.J....|..J...#F-.JL.-.....7..7.-...-..-7....-.....F.|.7.#...7L.#.7...|.7..#.J....F...#.|..7|.7...|\n" +
        "...F.F..-.L...J.7.J....|......-.|L.|.F.F7......-....-.|.........7.-7....|..L.F....-.--....||.F...|..............|...-....|....L.J..F.....F..\n" +
        "......#..-...L.......#....#...............#..#.....L...L..#..#........L-...............-J.........L..#..#.....#..#.....#....#.......##.-....";
  }
}
