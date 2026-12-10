/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Fixture test for the loading phases of {@code XmlReader.ReadContext.toLogisimFile}: libraries,
 * circuits and the top-level elements (main circuit, options, messages) must all be applied.
 */
class XmlReaderLoadPhasesTest {

  private static final String FIXTURE =
      """
      <?xml version="1.0" encoding="UTF-8" standalone="no"?>
      <project source="3.8.0" version="1.0">
        <lib desc="#Wiring" name="0"/>
        <lib desc="#Gates" name="1"/>
        <main name="second"/>
        <options/>
        <mappings/>
        <toolbar/>
        <message value="hello from fixture"/>
        <circuit name="first"/>
        <circuit name="second"/>
      </project>
      """;

  @Test
  void loadsLibrariesCircuitsAndTopLevelElements() throws Exception {
    final var in = new ByteArrayInputStream(FIXTURE.getBytes(StandardCharsets.UTF_8));
    final var file = LogisimFile.load(in, new Loader(null));

    final var libNames = file.getLibraries().stream().map(lib -> lib.getName()).toList();
    assertTrue(libNames.containsAll(List.of("Wiring", "Gates")), libNames.toString());

    final var circuitNames = file.getCircuits().stream().map(c -> c.getName()).toList();
    assertEquals(List.of("first", "second"), circuitNames);

    assertEquals("second", file.getMainCircuit().getName());
    assertEquals("hello from fixture", file.getMessage());
  }
}
