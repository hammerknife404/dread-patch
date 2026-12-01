package io.github.hammerknife404.dreadpatch.spell;

import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.resources.ResourceLocation;

/**
 * One of her spells: its id ({@code dreadpatch:<name>}), its default config, and its school, Rimefrost, whatever an
 * older world's Iron's config says ({@link DreadSpells}).
 */
public abstract class RimefrostSpell extends AbstractSpell {
    private final ResourceLocation id;
    private final DefaultConfig defaultConfig;

    protected RimefrostSpell(String name, DefaultConfig defaultConfig) {
        this.id = DreadPatch.id(name);
        this.defaultConfig = defaultConfig;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return this.id;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return this.defaultConfig;
    }

    @Override
    public SchoolType getSchoolType() {
        return DreadSpells.school();
    }
}
