/*
 * Logisim-evolution - digital logic design tool and simulator
 * Copyright by the Logisim-evolution developers
 *
 * https://github.com/logisim-evolution/
 *
 * This is free software released under GNU GPLv3 license
 */

package com.cburch.logisim.gui.start;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cburch.logisim.file.Loader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for the autosave discovery helper extracted from {@link Startup#run()}. */
public class StartupAutosaveTest {

  private static final String PREFIX = Loader.LOGISIM_UNNAMED_AUTOSAVE_PREFIX;
  private static final String SUFFIX = Loader.LOGISIM_UNNAMED_AUTOSAVE_SUFFIX;

  @TempDir Path home;

  private void touch(String name) throws IOException {
    Files.createFile(home.resolve(name));
  }

  @Test
  void findsOnlyFilesWithAutosavePrefixAndSuffix() throws IOException {
    touch(PREFIX + "1" + SUFFIX);
    touch(PREFIX + "2" + SUFFIX);
    touch("project.circ"); // ordinary circuit file
    touch(PREFIX + "3.txt"); // right prefix, wrong suffix
    touch("other" + SUFFIX); // right suffix, wrong prefix

    final var found = Startup.findUnnamedAutosaves(home.toFile());
    final var names = Arrays.stream(found).map(File::getName).sorted().toArray(String[]::new);

    assertArrayEquals(new String[] {PREFIX + "1" + SUFFIX, PREFIX + "2" + SUFFIX}, names);
  }

  @Test
  void returnsEmptyArrayWhenNoAutosavesExist() throws IOException {
    touch("project.circ");
    assertEquals(0, Startup.findUnnamedAutosaves(home.toFile()).length);
  }
}
