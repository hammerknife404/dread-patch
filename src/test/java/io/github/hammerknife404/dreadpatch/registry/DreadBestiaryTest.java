package io.github.hammerknife404.dreadpatch.registry;

import com.iafenvoy.iceandfire.data.BestiaryPage;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Each of our Bestiary entries has a text file for every spread its count promises, none past it, and a title. */
class DreadBestiaryTest {
    private static final String TEXT = "/assets/iceandfire/lang/bestiary/en_us_0/";

    @Test
    void everySpreadHasItsText() throws IOException {
        for (BestiaryPage page : DreadBestiary.PAGES) {
            assertTrue(page.name().startsWith("dreadpatch_"), page.name() + " would share Ice and Fire's file names");
            for (int i = 0; i <= page.pageCount(); i++) {
                try (InputStream in = DreadBestiaryTest.class.getResourceAsStream(TEXT + page.name() + "_" + i + ".txt")) {
                    assertNotNull(in, page.name() + " has no spread " + i);
                }
            }
            assertNull(DreadBestiaryTest.class.getResource(TEXT + page.name() + "_" + (page.pageCount() + 1) + ".txt"),
                    page.name() + " has a spread past its count");
        }
    }

    @Test
    void theQueensDrawingIsTheGamesFrame() throws IOException {
        try (InputStream in = DreadBestiaryTest.class.getResourceAsStream(TEXT + "dreadpatch_dread_queen_0.txt")) {
            assertNotNull(in);
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String frame = " 0 0 " + io.github.hammerknife404.dreadpatch.client.BestiarySketches.QUEEN_WIDTH + " "
                    + io.github.hammerknife404.dreadpatch.client.BestiarySketches.QUEEN_HEIGHT + " ";
            assertTrue(text.matches("(?s).*<image><dreadpatch_queen\\.png -?\\d+ -?\\d+" + frame + ".*"),
                    "make_bestiary.py's RUNTIME frame matches BestiarySketches'");
        }
    }

    @Test
    void everyEntryHasATitle() throws IOException {
        String lang;
        try (InputStream in = DreadBestiaryTest.class.getResourceAsStream("/assets/dreadpatch/lang/en_us.json")) {
            assertNotNull(in);
            lang = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        for (BestiaryPage page : DreadBestiary.PAGES) {
            assertTrue(lang.contains("\"bestiary." + page.name() + "\""), page.name() + " has no title");
        }
        assertEquals(7, DreadBestiary.PAGES.size());
    }
}
