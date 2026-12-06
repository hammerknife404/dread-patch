package io.github.hammerknife404.dreadpatch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

/** 1.0.15: a config file from before the sections moved keeps its values. */
class DreadPatchConfigMigrationTest {
    @Test
    void movedSettingsKeepTheirValues(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("dreadpatch-server.toml");
        Files.writeString(file, """
                [dreadlands]
                \tencounter_reset_hours = 2.0
                \tphantoms = 17
                \tdread_light_freeze_minutes = 40.0
                [risen]
                \tdeep_dread_fish = 9
                \tcave_dread_phantoms = 12
                [siphon]
                \tsiphon_max_targets = 7
                \tbolt_siphon = 0.5
                \tbolt_siphon_scale = 0.75
                \tqueen_siphon_scale_hard = 0.25
                [regalia]
                \tcrown_storm_sight = false
                [doors]
                \tdread_break_doors_from = "NORMAL"
                """);
        // Eight moved (1.0.12's stale bolt_siphon value, where its section now goes, dropped); siphon_max_targets and cave_dread_phantoms are where they were.
        Assertions.assertEquals(8, DreadPatchConfig.migrate(file));
        String moved = Files.readString(file);
        Assertions.assertTrue(moved.matches("(?s).*\\[queen]\\s*encounter_reset_hours = 2\\.0.*"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[dreadlands\\.dread_phantoms]\\s*phantoms = 17.*"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[dreadlands\\.dread_fish]\\s*deep_dread_fish = 9.*"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[siphon\\.queen_siphon]\\s*queen_siphon_scale_hard = 0\\.25.*"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[queen\\.her_regalia]\\s*crown_storm_sight = false.*"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[blocks][^\\[]*dread_break_doors_from = \"NORMAL\".*"), moved);
        Assertions.assertFalse(moved.contains("doors =") || moved.contains("regalia ="), "emptied sections gone: " + moved);
        Assertions.assertTrue(moved.contains("dread_light_freeze_minutes = 40.0"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[siphon]\\s*siphon_max_targets = 7.*"), moved);
        Assertions.assertTrue(moved.matches("(?s).*\\[siphon\\.bolt_siphon]\\s*bolt_siphon_scale = 0\\.75.*"), moved);
        // Run again: nothing left to move.
        Assertions.assertEquals(0, DreadPatchConfig.migrate(file));
    }

    @Test
    void noFileNothingMoved(@TempDir Path dir) {
        Assertions.assertEquals(0, DreadPatchConfig.migrate(dir.resolve("missing.toml")));
    }
}
