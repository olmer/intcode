package aoc2025;

import java.util.List;
import tools.Parse;

public class Aoc2512 extends AbstractAoc {
  long part1(String[] in) {
    if (in.length <= 1) return 0;
    List<Integer> shapes = List.of(7, 7, 7, 5, 7, 6);
    long r = 0;
    for (String s : in) {
      List<Integer> ini = Parse.integers(s);
      int area = ini.get(0) * ini.get(1);
      for (int i = 2; i < ini.size(); i++) {
        area -= ini.get(i) * shapes.get(i - 2);
      }
      if (area >= 0) r++;
    }
    return r;
  }

  long part2(String[] in) {
    return 0;
  }

  public static void main(String[] args) {
    (new Aoc2512()).start();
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
    return "";
  }

  @Override
  String getRealInput() {
    return "40x46: 39 54 54 49 46 41";
  }
}
