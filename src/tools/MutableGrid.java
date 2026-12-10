package tools;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class MutableGrid {
  private static char EMPTY_TILE = '.';
  private static Set<Character> WALKABLE = Set.of('.');
  private static Set<Character> NOT_WALKABLE = Set.of('O', '#');

  private char[][] data;

  public MutableGrid(String[] input) {
    data = Arrays.stream(input).map(String::toCharArray).toArray(char[][]::new);
  }

  public Pair<Integer, Integer> move(Pair<Integer, Integer> coord, Direction dir) {
    var offset = NEIGHBOURS.get(dir);
    int newCol = coord.getKey() + offset.getKey();
    int newRow = coord.getValue() + offset.getValue();
    if (newCol < 0 || newRow < 0 || newRow >= data.length || newCol >= data[newRow].length) {
      return coord;
    }
    if (NOT_WALKABLE.contains(data[newRow][newCol])) {
      return coord;
    }
    char c = data[coord.getValue()][coord.getKey()];
    data[coord.getValue()][coord.getKey()] = EMPTY_TILE;
    data[newRow][newCol] = c;
    return new Pair<>(newCol, newRow);
  }

  public List<Pair<Integer, Integer>> find(char c) {
    List<Pair<Integer, Integer>> r = new ArrayList<>();
    for (int i = 0; i < data.length; i++) {
      for (int j = 0; j < data[i].length; j++) {
        if (data[i][j] == c) {
          r.add(new Pair<>(j, i));
        }
      }
    }

    return r;
  }

  public List<Character> getValidNeighbours(int col, int row) {
    List<Character> r = new ArrayList<>();
    for (var coords : getValidNeighbourCoordinates(col, row)) {
      r.add(data[coords.getValue()][coords.getKey()]);
    }
    return r;
  }

  public List<Pair<Character, Pair<Integer, Integer>>> getValidNeighboursWithCoords(int col, int row, Direction... dirs) {
    List<Pair<Character, Pair<Integer, Integer>>> r = new ArrayList<>();
    for (var coords : getValidNeighbourCoordinates(col, row, dirs)) {
      r.add(new Pair<>(data[coords.getValue()][coords.getKey()], coords));
    }
    return r;
  }

  private List<Pair<Integer, Integer>> getValidNeighbourCoordinates(int col, int row) {
    return getValidNeighbourCoordinates(col, row, Direction.values());
  }

  private List<Pair<Integer, Integer>> getValidNeighbourCoordinates(int col, int row, Direction... dirs) {
    List<Pair<Integer, Integer>> r = new ArrayList<>();
    for (Direction dir : dirs) {
      int dCol = NEIGHBOURS.get(dir).getKey();
      int dRow = NEIGHBOURS.get(dir).getValue();
      int newCol = col + dCol;
      int newRow = row + dRow;
      if (dCol == 0 && dRow == 0 || newCol < 0 || newRow < 0 || newCol >= this.cols() || newRow >= this.rows()) {
        continue;
      }
      r.add(new Pair<>(newCol, newRow));
    }
    return r;
  }

  public enum Direction {
    NW, N, NE, W, E, SW, S, SE
  }

  public static final Direction[] CARDINAL = {Direction.N, Direction.W, Direction.E, Direction.S};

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

  @Override
  public String toString() {
    StringBuilder s = new StringBuilder();
    for (var i = 0; i < data.length; i++) {
      for (var j = 0; j < data[i].length; j++) {
        s.append(data[i][j]);
      }
      s.append('\n');
    }
    return s.toString();
  }

  public int cols() {
    return data[0].length;
  }

  public int rows() {
    return data.length;
  }

  public char get(int col, int row) {
    return data[row][col];
  }

  public Optional<Character> getMaybe(int col, int row) {
    if (col < 0 || col >= cols() || row < 0 || row >= rows()) return Optional.empty();
    return Optional.of(get(col, row));
  }

  public void set(int col, int row, char c) {
    data[row][col] = c;
  }

  public void set(Pair<Integer, Integer> coord, char c) {
    set(coord.getKey(), coord.getValue(), c);
  }
}
