package aoc2026;

import java.util.Arrays;

public class Aoc2604 extends AbstractAoc {
  long part1(String[] in) {
    int r = 0;
    for (String s : in) {
      for (int len = 1; len <= s.length(); len++) {
        char[] seq = new char[len];
        Arrays.fill(seq, '?');

        boolean needToExpand = false;
        boolean reachedEnd = false;
        while (!needToExpand && !reachedEnd) {
          for (int startIdx = 0; !reachedEnd; startIdx += len) {
            boolean haveSetNewChar = false;
            // check all characters in current sequence
            for (int i = startIdx; i < startIdx + len; i++) {
              if (i >= s.length()) {
                reachedEnd = true;
                break;
              }
              if (s.charAt(i) != '?' && s.charAt(i) != seq[i - startIdx]) {
                if (seq[i - startIdx] != '?') {
                  // invalid sequence, need to expand
                  needToExpand = true;
                  break;
                } else {
                  // need to set a character into wildcard sequence and start over
                  seq[i - startIdx] = s.charAt(i);
                  haveSetNewChar = true;
                  break;
                }
              }
            }
            if (haveSetNewChar || needToExpand) {
              break;
            }
          }
        }
        if (reachedEnd) {
          r += len;
          break;
        }
      }
    }
    return r;
  }

  long part2(String[] in) {
    int r = 0;
    String s = String.join("", in);
    for (int len = 1; len <= s.length(); len++) {
      char[] seq = new char[len];
      Arrays.fill(seq, '?');

      boolean needToExpand = false;
      boolean reachedEnd = false;
      while (!needToExpand && !reachedEnd) {
        for (int startIdx = 0; !reachedEnd; startIdx += len) {
          boolean haveSetNewChar = false;
          // check all characters in current sequence
          for (int i = startIdx; i < startIdx + len; i++) {
            if (i >= s.length()) {
              reachedEnd = true;
              break;
            }
            if (s.charAt(i) != '?' && s.charAt(i) != seq[i - startIdx]) {
              if (seq[i - startIdx] != '?') {
                // invalid sequence, need to expand
                needToExpand = true;
                break;
              } else {
                // need to set a character into wildcard sequence and start over
                seq[i - startIdx] = s.charAt(i);
                haveSetNewChar = true;
                break;
              }
            }
          }
          if (haveSetNewChar || needToExpand) {
            break;
          }
        }
      }
      if (reachedEnd) {
        r += len;
        break;
      }
    }
    return r;
  }

  public static void main(String[] args) {
    (new Aoc2604()).start();
  }

  @Override
  long getTestExpected1() {
    return 31;
  }

  @Override
  long getTestExpected2() {
    return 16;
  }

  @Override
  String getTestInput() {
    return "rro??\n" +
        "?g\n" +
        "?g???\n" +
        "??r?????\n" +
        "??g?\n" +
        "??\n" +
        "yy?v?o\n" +
        "???v\n" +
        "b?g??\n" +
        "?y??v?or\n" +
        "????r?o\n" +
        "??\n" +
        "?????\n" +
        "?r??v?r";
  }

  @Override
  String getRealInput() {
    return "rgbrgbrgbr\n" +
        "?rv\n" +
        "o??v???y\n" +
        "??bg?v??\n" +
        "??b?????\n" +
        "???";
  }
}
