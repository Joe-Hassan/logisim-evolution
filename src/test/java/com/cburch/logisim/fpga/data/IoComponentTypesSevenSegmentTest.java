/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.fpga.data;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Characterization tests for the seven-segment cases in {@link IoComponentTypes} that used to
 * rely on switch fall-through, plus the LED-array output label fallback.
 */
public class IoComponentTypesSevenSegmentTest {

  private static final int DP = com.cburch.logisim.std.io.SevenSegment.DP;

  // Expected maps captured from the original implementation (one cell per segment slot).
  static Stream<Arguments> rotations() {
    return Stream.of(
        Arguments.of(IoComponentTypes.ROTATION_ZERO, 5, 7, new Integer[][] {
            {-1, 5, 5, -1, 4, 4, -1}, {0, -1, -1, 6, -1, -1, 3}, {0, -1, -1, 6, -1, -1, 3},
            {-1, 1, 1, -1, 2, 2, -1}, {-1, -1, -1, -1, -1, -1, 7}}),
        Arguments.of(IoComponentTypes.ROTATION_CW_90, 7, 5, new Integer[][] {
            {-1, 3, 3, -1, 7}, {4, -1, -1, 2, -1}, {4, -1, -1, 2, -1}, {-1, 6, 6, -1, -1},
            {5, -1, -1, 1, -1}, {5, -1, -1, 1, -1}, {-1, 0, 0, -1, -1}}),
        Arguments.of(IoComponentTypes.ROTATION_CCW_90, 7, 5, new Integer[][] {
            {-1, -1, 0, 0, -1}, {-1, 1, -1, -1, 5}, {-1, 1, -1, -1, 5}, {-1, -1, 6, 6, -1},
            {-1, 2, -1, -1, 4}, {-1, 2, -1, -1, 4}, {7, -1, 3, 3, -1}}),
        Arguments.of(IoComponentTypes.ROTATION_180, 5, 7, new Integer[][] {
            {7, -1, -1, -1, -1, -1, -1}, {-1, 2, 2, -1, 1, 1, -1}, {3, -1, -1, 6, -1, -1, 0},
            {3, -1, -1, 6, -1, -1, 0}, {-1, 4, 4, -1, 5, 5, -1}}));
  }

  private static Integer[][] map(IoComponentTypes type, int rotation, int width, int height) {
    final var result = new Integer[width][height];
    IoComponentTypes.getPartialMapInfo(result, width, height, 8, 0, 0, rotation, type);
    return result;
  }

  @ParameterizedTest
  @MethodSource("rotations")
  void sevenSegmentWithDecimalPointMapsEverySegment(
      int rotation, int width, int height, Integer[][] expected) {
    assertArrayEquals(expected, map(IoComponentTypes.SevenSegment, rotation, width, height));
  }

  @ParameterizedTest
  @MethodSource("rotations")
  void sevenSegmentWithoutDecimalPointLeavesDpCellUnmapped(
      int rotation, int width, int height, Integer[][] withDp) {
    final var expected = new Integer[width][height];
    for (var x = 0; x < width; x++) {
      for (var y = 0; y < height; y++) {
        expected[x][y] = withDp[x][y] == DP ? -1 : withDp[x][y];
      }
    }
    assertArrayEquals(expected, map(IoComponentTypes.SevenSegmentNoDp, rotation, width, height));
  }

  @Test
  void ledArrayOutputLabelUsesRowAndColumnWhenInRange() {
    assertEquals("Row_1_Col_2", IoComponentTypes.getOutputLabel(12, 3, 4, 6, IoComponentTypes.LedArray));
  }

  @Test
  void ledArrayOutputLabelFallsBackToPinLabelWhenOutOfRange() {
    final var pinLabel = IoComponentTypes.getOutputLabel(12, 3, 4, 20, IoComponentTypes.Led);
    assertEquals(pinLabel, IoComponentTypes.getOutputLabel(12, 3, 4, 20, IoComponentTypes.LedArray));
    final var noGrid = IoComponentTypes.getOutputLabel(12, 0, 0, 5, IoComponentTypes.Led);
    assertEquals(noGrid, IoComponentTypes.getOutputLabel(12, 0, 0, 5, IoComponentTypes.LedArray));
  }
}
