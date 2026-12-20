package io.github.hammerknife404.dreadpatch.registry;

import com.iafenvoy.iceandfire.data.BestiaryPage;
import com.iafenvoy.iceandfire.registry.IafRegistries;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import net.minecraft.core.Registry;

import java.util.List;

/**
 * Our entries in Ice and Fire's Bestiary (1.0.36, the owner: "Setup all 7 of your planned entries keeping the lecturn
 * only method"). Ice and Fire keeps its pages in its own registry ({@link IafRegistries#BESTIARY_PAGE}, a plain one
 * NeoForge neither manages nor freezes) and fills it from its constructor; ours go in from ours, which runs after its
 * (it's ordered before us). Its Lectern then deals them out with its own, a random page a book lacks for its
 * manuscripts: the only way to get them.
 * <p>
 * A page is its name and its last file's number: its title is lang {@code bestiary.<name>}, its spreads
 * {@code iceandfire:lang/bestiary/en_us_0/<name>_0.txt} to {@code _<pages>.txt}, its drawings on
 * {@code iceandfire:textures/gui/bestiary/dreadpatch_drawings.png}, all made by {@code tools/sprites/make_bestiary.py}
 * from {@code tools/bestiary/}. Under Ice and Fire's namespace, as its screen reads only there; each named
 * {@code dreadpatch_*}, so none of its own is replaced.
 */
public final class DreadBestiary {
    /** Each entry: its name (and its files' prefix) and its last spread's number. */
    static final List<BestiaryPage> PAGES = List.of(
            new BestiaryPage("dreadpatch_dread_queen", 2),
            new BestiaryPage("dreadpatch_rimefrost_dragons", 1),
            new BestiaryPage("dreadpatch_dread_phantoms", 1),
            new BestiaryPage("dreadpatch_dread_fish", 1),
            new BestiaryPage("dreadpatch_dreadlands", 2),
            new BestiaryPage("dreadpatch_rimefrost_forge", 1),
            new BestiaryPage("dreadpatch_rimefrost_arts", 1));

    private DreadBestiary() {
    }

    /** Each page as {@code dreadpatch:<name without its prefix>}, the id a bestiary stack stores it by. */
    public static void register() {
        for (BestiaryPage page : PAGES) {
            Registry.register(IafRegistries.BESTIARY_PAGE, DreadPatch.id(page.name().substring("dreadpatch_".length())), page);
        }
    }
}
