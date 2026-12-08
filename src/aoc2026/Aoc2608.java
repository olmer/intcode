package aoc2026;

import tools.Parse;

public class Aoc2608 extends AbstractAoc {
  long part1(String[] in) {
    int t = 1;
    String str = in[0].split(" ")[1];
    int l = str.length();
    int len = l;
    int length = Parse.integers(in[2]).get(0);
    long start = Parse.longs(in[1]).get(0) + 100000000000000L;

    StringBuilder res = new StringBuilder();
    for (long i = start; i < start + length; i++) {
      long idx = calcIdx(i, len);
      res.append(str.charAt((int) idx - 1));
    }
    System.out.println(res);
    return 0;
  }

  long calcIdx(long num, long len) {
    if (num <= len) return num;

    long step = calculateX(num - len - 1, 0) + 1;
    long previousLength = calculateY(step - 1, len);

    long offset = 2 * step - (num - previousLength);

    return calcIdx(offset, len);
  }

  long calculateX(long y, long offset) {
    long n = 1 + 8L * (y - offset);
    return ((integerSqrt(n) - 1) / 2);
  }

  long integerSqrt(long n) {
    long r = (long) Math.sqrt(n);
    while (r * r > n) r--;
    while ((r + 1) * (r + 1) <= n) r++;
    return r;
  }

  long calculateY(long x, long offset) {
    return offset + x * (x + 1) / 2;
  }

  long part2(String[] in) {
    return 0;
  }

  static void main(String[] args) {
    (new Aoc2608()).start();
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
    return "Seed: abcde\n" +
        "Password start: 60\n" +
        "Password length: 8";
  }

  @Override
  String getRealInput() {
    return "Seed: abcde\n" +
        "Password start: 60\n" +
        "Password length: 8";
  }
}
