package io.github.hammerknife404.dreadpatch.client;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * NeoForge's config screen for ours, but Withering Rime's heal scales (each 0, 0.25, 0.5, 0.75 or 1) on sliders that
 * step by a quarter, not text boxes (1.0.26, the owner: "Change the withering rime healing mod config changes to sliders
 * instead of text field inputs that have pre-determined values"). NeoForge gives a slider only to a whole-number range, so
 * the values stay as they were in the file (decimals, the same keys) and only the screen's widget is ours. Every
 * sub-section is ours too, so the scales a section down get theirs.
 */
public final class DreadConfigScreen {
    /** NeoForge's own keys for a section's button ("%s..." round "Edit"). */
    private static final String SECTION = "neoforge.configuration.uitext.section";
    private static final String SECTION_TEXT = "neoforge.configuration.uitext.sectiontext";

    private DreadConfigScreen() {
    }

    public static Screen create(ModContainer mod, Screen parent) {
        return new ConfigurationScreen(mod, parent, Section::new);
    }

    /** Whether the value under {@code key} is a heal scale, in quarters. */
    static boolean quarters(String key) {
        return key.startsWith("queen_siphon_scale_") || key.startsWith("dread_siphon_scale_") || key.equals("bolt_siphon_scale");
    }

    /** A quarter count as shown: 0, 0.25, 0.5, 0.75, 1. */
    static String shown(int quarters) {
        return switch (quarters) {
            case 0 -> "0";
            case 1 -> "0.25";
            case 2 -> "0.5";
            case 3 -> "0.75";
            default -> "1";
        };
    }

    static final class Section extends ConfigurationScreen.ConfigurationSectionScreen {
        Section(ConfigurationScreen parent, ModConfig.Type type, ModConfig config, Component title) {
            super(parent, type, config, title);
        }

        Section(Context parentContext, Screen parent, Map<String, Object> valueSpecs, String key,
                Set<? extends UnmodifiableConfig.Entry> entries, Component title) {
            super(parentContext, parent, valueSpecs, key, entries, title);
        }

        @Override
        @Nullable
        protected Element createDoubleValue(String key, ModConfigSpec.ValueSpec spec, Supplier<Double> source, Consumer<Double> target) {
            if (!quarters(key)) {
                return super.createDoubleValue(key, spec, source, target);
            }
            int now = (int) Math.round(Math.max(0.0, Math.min(1.0, source.get())) * 4.0);
            return new Element(getTranslationComponent(key), getTooltipComponent(key, null),
                    new OptionInstance<>(getTranslationKey(key), getTooltip(key, null),
                            (caption, quarters) -> Component.literal(shown(quarters)), new OptionInstance.IntRange(0, 4),
                            null, now, quarters -> {
                                double value = quarters / 4.0;
                                if (value != source.get()) {
                                    this.undoManager.add(v -> {
                                        target.accept(v);
                                        this.onChanged(key);
                                    }, value, v -> {
                                        target.accept(v);
                                        this.onChanged(key);
                                    }, source.get());
                                }
                            }));
        }

        /** As NeoForge's, but the section opened is ours. */
        @Override
        @SuppressWarnings("deprecation")
        @Nullable
        protected Element createSection(String key, UnmodifiableConfig subconfig, UnmodifiableConfig subsection) {
            if (subconfig.isEmpty()) {
                return null;
            }
            return new Element(Component.translatable(SECTION, getTranslationComponent(key)), getTooltipComponent(key, null),
                    Button.builder(Component.translatable(SECTION, Component.translatable(I18n.exists(getTranslationKey(key) + ".button") ? getTranslationKey(key) + ".button" : SECTION_TEXT)),
                                    button -> this.minecraft.setScreen(this.sectionCache.computeIfAbsent(key,
                                            k -> new Section(this.context, this, subconfig.valueMap(), key, subsection.entrySet(),
                                                    Component.translatable(getTranslationKey(key))).rebuild())))
                            .tooltip(Tooltip.create(getTooltipComponent(key, null)))
                            .width(Button.DEFAULT_WIDTH)
                            .build(),
                    false);
        }
    }
}
