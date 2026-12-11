/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Characterization tests for {@link Value#fromLogString(BitWidth, String)}. */
public class ValueFromLogStringTest {

  static Stream<Arguments> validInputs() {
    return Stream.of(
        // width, text, expected unknown mask, expected value bits
        Arguments.of(8, "0x2A", 0L, 0x2AL),
        Arguments.of(8, "0o17", 0L, 017L),
        Arguments.of(4, "0b1010", 0L, 0b1010L),
        Arguments.of(4, "1010", 0L, 0b1010L), // length == width -> binary
        Arguments.of(8, "42", 0L, 42L),
        Arguments.of(8, "-1", 0L, 0xFFL), // signed decimal, two's complement
        Arguments.of(8, "-128", 0L, 0x80L),
        Arguments.of(8, "127", 0L, 127L),
        Arguments.of(16, "0x00_FF", 0L, 0xFFL), // underscores ignored
        Arguments.of(8, "0x0x", 0x0FL, 0L), // x = unknown hex digit
        Arguments.of(4, "0b1x0x", 0b0101L, 0b1000L),
        Arguments.of(32, "0xFFFFFFFF", 0L, 0xFFFFFFFFL));
  }

  @ParameterizedTest
  @MethodSource("validInputs")
  void parsesValidInput(int width, String text, long unknown, long value) throws Exception {
    final var expected = Value.createUnsafe(width, 0, unknown, value);
    assertEquals(expected, Value.fromLogString(BitWidth.create(width), text));
  }

  static Stream<Arguments> invalidInputs() {
    return Stream.of(
        Arguments.of(8, "0x", "expected digits"),
        Arguments.of(8, "0xG1", "Unexpected character 'G' in \"0xG1\""),
        Arguments.of(8, "0b12", "Unexpected character '2' in \"0b12\""),
        Arguments.of(8, "0x1FF",
            "Too many bits in \"0x1FF\" expected 8 bits did you mean [12]?"
                + " Remember that 0x means hex and each hex digit is 4 bits"),
        Arguments.of(4, "0b10101",
            "Too many bits in \"0b10101\" expected 4 bits did you mean [5]?"
                + " Remember that 0b means binary and each binary digit is 1 bit"),
        Arguments.of(4, "0o77",
            "Too many bits in \"0o77\" expected 4 bits did you mean [6]?"
                + " Remember that 0o means octal and each octal digit is 3 bits"),
        Arguments.of(8, "128", "Too many bits in \"128\" expected 8 bits did you mean [9]?"),
        Arguments.of(8, "-129", "Too many bits in \"-129\" expected 8 bits did you mean [9]?"),
        Arguments.of(1, "-2", "Too many bits in \"-2\" expected 1 bit did you mean [3]?"));
  }

  @ParameterizedTest
  @MethodSource("invalidInputs")
  void rejectsInvalidInputWithSameMessage(int width, String text, String message) {
    final var ex =
        assertThrows(Exception.class, () -> Value.fromLogString(BitWidth.create(width), text));
    assertEquals(message, ex.getMessage());
  }
}
