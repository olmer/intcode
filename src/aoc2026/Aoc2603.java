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
            int ii = i;
            int jj = j;
            if (ii < 0 || ii >= in.length || jj < 0 || jj >= in[0].length() || in[ii].charAt(jj) != '#') {
              continue;
            }
            jj += squareSize;
            ii += rotation;
            if (ii < 0 || ii >= in.length || jj < 0 || jj >= in[0].length() || in[ii].charAt(jj) != '#') {
              continue;
            }

            jj -= rotation;
            ii += squareSize;
            if (ii < 0 || ii >= in.length || jj < 0 || jj >= in[0].length() || in[ii].charAt(jj) != '#') {
              continue;
            }


            jj -= squareSize;
            ii -= rotation;
            if (ii < 0 || ii >= in.length || jj < 0 || jj >= in[0].length() || in[ii].charAt(jj) != '#') {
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
