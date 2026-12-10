package tools;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Grid {
  public static List<Character> getValidNeighbours(int col, int row, String[] data) {
    List<Character> r = new ArrayList<>();
    for (var coords : getValidNeighbourCoordinates(col, row, data)) {
      r.add(data[coords.getValue()].charAt(coords.getKey()));
    }
    return r;
  }

  public static List<Pair<Character, Pair<Integer, Integer>>> getValidNeighboursWithCoords(int col, int row, String[] data) {
    return getValidNeighboursWithCoords(col, row, data, Direction.values());
  }

  public static List<Pair<Character, Pair<Integer, Integer>>> getValidNeighboursWithCoords(int col, int row, String[] data, Direction... dirs) {
    List<Pair<Character, Pair<Integer, Integer>>> r = new ArrayList<>();
    for (var coords : getValidNeighbourCoordinates(col, row, data, dirs)) {
      r.add(new Pair<>(data[coords.getValue()].charAt(coords.getKey()), coords));
    }
    return r;
  }

  public static Map<Direction, Pair<Character, Pair<Integer, Integer>>> getValidNeighboursWithCoordsMapped(int col, int row, String[] data, Direction... dirs) {
    Map<Direction, Pair<Character, Pair<Integer, Integer>>> r = new HashMap<>();
    for (var entry : getValidNeighbourCoordinatesMapped(col, row, data, dirs).entrySet()) {
      r.put(entry.getKey(), new Pair<>(data[entry.getValue().getValue()].charAt(entry.getValue().getKey()), entry.getValue()));
    }
    return r;
  }

  private static List<Pair<Integer, Integer>> getValidNeighbourCoordinates(int col, int row, String[] data) {
    return getValidNeighbourCoordinates(col, row, data, Direction.values());
  }

  private static List<Pair<Integer, Integer>> getValidNeighbourCoordinates(int col, int row, String[] data, Direction... dirs) {
    List<Pair<Integer, Integer>> r = new ArrayList<>();
    for (Direction dir : dirs) {
      int dCol = NEIGHBOURS.get(dir).getKey();
      int dRow = NEIGHBOURS.get(dir).getValue();
      int newCol = col + dCol;
      int newRow = row + dRow;
      if (dCol == 0 && dRow == 0 || newCol < 0 || newRow < 0 || newCol >= data[0].length() || newRow >= data.length) {
        continue;
      }
      r.add(new Pair<>(newCol, newRow));
    }
    return r;
  }

  public static Map<Direction, Pair<Integer, Integer>> getValidNeighbourCoordinatesMapped(int col, int row, String[] data, Direction... dirs) {
    Map<Direction, Pair<Integer, Integer>> r = new HashMap<>();
    if (dirs == null) return r;
    for (Direction dir : dirs) {
      int dCol = NEIGHBOURS.get(dir).getKey();
      int dRow = NEIGHBOURS.get(dir).getValue();
      int newCol = col + dCol;
      int newRow = row + dRow;
      if (dCol == 0 && dRow == 0 || newCol < 0 || newRow < 0 || newCol >= data[0].length() || newRow >= data.length) {
        continue;
      }
      r.put(dir, new Pair<>(newCol, newRow));
    }
    return r;
  }

  public static Map<Direction, List<Pair<Character, Pair<Integer, Integer>>>> getBeams(int col, int row, String[] data, int fromIncl, int toExcl, Direction... dirs) {
    Map<Direction, List<Pair<Character, Pair<Integer, Integer>>>> r = new HashMap<>();
    for (Direction dir : dirs) {
      r.put(dir, getBeam(col, row, data, fromIncl, toExcl, dir));
    }
    return r;
  }

  public static Map<Direction, List<Pair<Character, Pair<Integer, Integer>>>> getBeams(int col, int row, String[] data, int len, Direction... dirs) {
    return getBeams(col, row, data, 0, len, dirs);
  }

  public static List<Pair<Character, Pair<Integer, Integer>>> getBeam(int col, int row, String[] data, int fromIncl, int toExcl, Direction dir) {
    List<Pair<Character, Pair<Integer, Integer>>> r = new ArrayList<>();
    int newCol = col;
    int newRow = row;
    for (int i = 0; i < toExcl; i++) {
      newCol += NEIGHBOURS.get(dir).getKey();
      newRow += NEIGHBOURS.get(dir).getValue();
      if (i < fromIncl) {
        continue;
      }
      if (newCol < 0 || newRow < 0 || newCol >= data[0].length() || newRow >= data.length) {
        continue;
      }
      r.add(new Pair<>(data[newRow].charAt(newCol), new Pair<>(newCol, newRow)));
    }
    return r;
  }

  public static List<Pair<Integer, Integer>> find(String[] data, char c) {
    List<Pair<Integer, Integer>> r = new ArrayList<>();
    for (int row = 0; row < data.length; row++) {
      for (int col = 0; col < data[row].length(); col++) {
        if (data[row].charAt(col) == c) {
          r.add(new Pair<>(col, row));
        }
      }
    }

    return r;
  }

  public enum Direction {
    NW, N, NE, W, E, SW, S, SE
  }

  public static final Direction[] CARDINAL = {Direction.N, Direction.W, Direction.E, Direction.S};

  public static Map<Direction, Direction> OPPOSITES = new HashMap<>() {{
    put(Direction.N, Direction.S);
    put(Direction.S, Direction.N);
    put(Direction.E, Direction.W);
    put(Direction.W, Direction.E);
  }};

  public static Map<Direction, Direction[]> POSSIBLE_DIRS_LEFT_RIGHT = Arrays
      .stream(Grid.CARDINAL)
      .collect(Collectors.toMap(
          ignored -> ignored,
          cardinalDir -> Arrays.stream(Grid.CARDINAL)
              .filter(ee -> ee != cardinalDir && ee != OPPOSITES.get(cardinalDir)).toArray(Direction[]::new)
      ));

  public static final Map<Direction, Pair<Integer, Integer>> NEIGHBOURS = new HashMap<>() {{
    put(Direction.NW, new Pair<>(-1, -1));
    put(Direction.N, new Pair<>(0, -1));
    put(Direction.NE, new Pair<>(1, -1));
    put(Direction.W, new Pair<>(-1, 0));
    put(Direction.E, new Pair<>(1, 0));
    put(Direction.SW, new Pair<>(-1, 1));
    put(Direction.S, new Pair<>(0, 1));
    put(Direction.SE, new Pair<>(1, 1));
  }};
}
