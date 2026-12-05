package aoc2026;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class Aoc2606 extends AbstractAoc {
  static class Button {
    public String in;

    public Button(String in) {
      this.in = in;
    }

    public long calc(long v) {
      return switch (in) {
        case "[oct]" -> Long.parseLong(Long.toOctalString(v));
        case "[bksp]" -> {
          if (v == 0) yield 0;
          yield v / 10;
        }
        default -> {
          if (in.charAt(1) == '*') yield v * Integer.parseInt(String.valueOf(in.charAt(2)));
          if (in.charAt(1) == '/') yield v / Integer.parseInt(String.valueOf(in.charAt(2)));
          if (in.charAt(2) == '-') yield Long.parseLong(String.valueOf(v).replaceAll(String.valueOf(in.charAt(1)), String.valueOf(in.charAt(4))));
          yield v * 10 + Integer.parseInt(String.valueOf(in.charAt(1)));
        }
      };
    }
  }

  long part1(String[] in) {
    List<Button> buttons = Stream.of(in[0].split(" ")).map(Button::new).toList();

    Set<Long> r = new HashSet<>();

    for (int i = 0; i < buttons.size(); i++) {
      for (int j = 0; j < buttons.size(); j++) {
        for (int k = 0; k < buttons.size(); k++) {
          long t = buttons.get(i).calc(buttons.get(j).calc(buttons.get(k).calc(0)));
          r.add(t);
        }
      }
    }

    return r.stream().mapToLong(Long::longValue).sum();
  }

  long part2(String[] in) {
    List<Button> buttons = Stream.of(in[0].split(" ")).map(Button::new).toList();
    Set<Long> r = new HashSet<>();
    iterate(r, 0, buttons);
    return r.stream().mapToLong(Long::longValue).sum();
  }

  long iterate(Set<Long> r, long cur, List<Button> butts) {
    long result = 0;
    for (Button but : butts) {
      long next = but.calc(cur);
      if (next >= 10_000) continue;
      if (!r.add(next)) continue;
      result += iterate(r, next, butts);
    }
    return result;
  }

  public static void main(String[] args) {
    (new Aoc2606()).start();
  }

  @Override
  long getTestExpected1() {
    return 4268;
  }

  @Override
  long getTestExpected2() {
    return 35332647;
  }

  @Override
  String getTestInput() {
    return "[9] [*9] [/2] [1->9] [oct] [bksp]";
  }

  @Override
  String getRealInput() {
    return "[9] [*9] [/2] [1->9] [oct] [bksp]";
  }
}
