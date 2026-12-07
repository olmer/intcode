
package aoc2015;

public class Aoc1510 extends AbstractAoc {
  long part1(String[] in) {
    String cur = in[0];
    for (int i = 0; i < 40; i++) {
      String next = "";
      int idx = 0;
      int count = 0;
      char c = 'd';
      while (idx < cur.length()) {
        char nextC = cur.charAt(idx);
        if (c != nextC) {
          if (c != 'd') {
            next = next + count + c;
          }
          count = 1;
          c = nextC;
        } else {
          count++;
        }
        idx++;
      }
      cur = next + count + c;
//      System.out.println(cur);
    }
    return cur.length();
  }

  long part2(String[] in) {
    String cur = in[0];
    for (int i = 0; i < 50; i++) {
      String next = "";
      int idx = 0;
      int count = 0;
      char c = 'd';
      while (idx < cur.length()) {
        char nextC = cur.charAt(idx);
        if (c != nextC) {
          if (c != 'd') {
            next = next + count + c;
          }
          count = 1;
          c = nextC;
        } else {
          count++;
        }
        idx++;
      }
      cur = next + count + c;
//      System.out.println(cur);
    }
    return cur.length();
  }

  public static void main(String[] args) {
    (new Aoc1510()).start();
  }

  @Override
  String getTestInput() {
    return "1";
  }

  @Override
  String getRealInput() {
    return "1113122113";
  }

  @Override
  long getTestExpected1() {
    return 1;
  }

  @Override
  long getTestExpected2() {
    return 2;
  }
}
