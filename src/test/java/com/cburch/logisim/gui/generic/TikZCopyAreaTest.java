/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.gui.generic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Characterization test for copying TikZ line and rectangle shapes through {@code copyArea}. The
 * expected output was captured before the clone-to-copy-constructor refactor. The flattened
 * rectangle copy (height 0) comes from the existing move() y-coordinate bug, which is tracked
 * separately and intentionally left unchanged here.
 */
class TikZCopyAreaTest {

  @TempDir Path tempDir;

  private static TikZWriter drawAndCopy() {
    final var writer = new TikZWriter();
    writer.drawLine(0, 0, 10, 0);
    writer.drawRoundRect(0, 20, 10, 10, 4, 4);
    writer.copyArea(0, 0, 40, 40, 50, 0);
    return writer;
  }

  @Test
  void copiedLineAndRectangleExportToTikZAsBefore() throws Exception {
    final var out = tempDir.resolve("copy.tex").toFile();
    drawAndCopy().writeFile(out);
    final var draws =
        Files.readAllLines(out.toPath()).stream().filter(l -> l.startsWith("\\draw")).toList();
    assertEquals(
        List.of(
            "\\draw [line width=1pt, custcol_000000] (0,0) -- (10,0);",
            "\\draw [line width=1pt, custcol_000000, shift={(5,25)}, x radius=2, y radius=2]"
                + " (3,-5) arc[start angle=270, delta angle=90] -- (5,3) arc[start angle=0,"
                + " delta angle=90] -- (-3,5) arc[start angle=90, delta angle=90] -- (-5,-3)"
                + " arc[start angle=180, delta angle=90] -- cycle;",
            "\\draw [line width=1pt, custcol_000000] (50,0) -- (60,0);",
            "\\draw [line width=1pt, custcol_000000, shift={(55,20)}, x radius=2, y radius=2]"
                + " (3,0) arc[start angle=270, delta angle=180] -- (-3,0) arc[start angle=90,"
                + " delta angle=180] -- cycle;"),
        draws);
  }

  @Test
  void copiedLineAndRectangleExportToSvgAsBefore() throws Exception {
    final var out = tempDir.resolve("copy.svg").toFile();
    drawAndCopy().writeSvg(100, 100, out);
    final var shapes =
        Files.readAllLines(out.toPath()).stream()
            .map(String::trim)
            .filter(l -> l.startsWith("<path") || l.startsWith("<rect"))
            .toList();
    assertEquals(
        List.of(
            "<path d=\"M0,0 H10\" fill=\"none\" stroke=\"#000000\" stroke-linecap=\"square\""
                + " stroke-width=\"1\"/>",
            "<rect fill=\"none\" height=\"10\" rx=\"2\" ry=\"2\" stroke=\"#000000\""
                + " stroke-linecap=\"square\" stroke-width=\"1\" width=\"10\" x=\"0\" y=\"20\"/>",
            "<path d=\"M50,0 H60\" fill=\"none\" stroke=\"#000000\" stroke-linecap=\"square\""
                + " stroke-width=\"1\"/>",
            "<rect fill=\"none\" height=\"0\" rx=\"2\" ry=\"2\" stroke=\"#000000\""
                + " stroke-linecap=\"square\" stroke-width=\"1\" width=\"10\" x=\"50\" y=\"20\"/>"),
        shapes);
  }
}
