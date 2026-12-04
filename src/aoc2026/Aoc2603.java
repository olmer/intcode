package aoc2026;

public class Aoc2603 extends AbstractAoc {
  long part1(String[] in) {
    long r = 0;

    for (int squareSize = 1; squareSize < in.length; squareSize++) {
      for (int i = 0; i < in.length - squareSize; i++) {
        for (int j = 0; j < in.length - squareSize; j++) {
          boolean valid = true;
          if (in[i].charAt(j) != '#') {
            valid = false;
          }
          if (in[i].charAt(j + squareSize) != '#') {
            valid = false;
          }
          if (in[i + squareSize].charAt(j + squareSize) != '#') {
            valid = false;
          }
          if (in[i + squareSize].charAt(j) != '#') {
            valid = false;
          }
          if (valid) {
            r++;
          }
        }
      }
    }

    return r;
  }

  long part2(String[] in) {
    long r = 0;

    for (int rotation = 0; rotation < in.length; rotation++) {
      for (int squareSize = 1; squareSize < in.length; squareSize++) {
        for (int i = 0; i < in.length; i++) {
          for (int j = 0; j < in[0].length(); j++) {
            int y = i;
            int x = j;
            if (y < 0 || y >= in.length || x < 0 || x >= in[0].length() || in[y].charAt(x) != '#') {
              continue;
            }
            x += squareSize;
            y += rotation;
            if (y < 0 || y >= in.length || x < 0 || x >= in[0].length() || in[y].charAt(x) != '#') {
              continue;
            }

            x -= rotation;
            y += squareSize;
            if (y < 0 || y >= in.length || x < 0 || x >= in[0].length() || in[y].charAt(x) != '#') {
              continue;
            }


            x -= squareSize;
            y -= rotation;
            if (y < 0 || y >= in.length || x < 0 || x >= in[0].length() || in[y].charAt(x) != '#') {
              continue;
            }

            r++;
          }
        }
      }
    }

    return r;
  }

  public static void main(String[] args) {
    (new Aoc2603()).start();
  }

  @Override
  long getTestExpected1() {
    return 91;
  }

  @Override
  long getTestExpected2() {
    return 196;
  }

  @Override
  String getTestInput() {
    return "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######";
  }

  @Override
  String getRealInput() {
    return "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######\n" +
        "#######";
  }
}
