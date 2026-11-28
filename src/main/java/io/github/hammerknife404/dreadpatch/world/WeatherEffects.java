package io.github.hammerknife404.dreadpatch.world;

import io.github.hammerknife404.dreadpatch.magic.WeatherRules;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Dreadlands' weather renewing its effects only when they're running out (0.98.29, the review's: every second it
 * renewed Rimefrost or Whiteout on everything under the sky, a packet each time to whoever could see it). Renewed once
 * what's left is within {@link WeatherRules#RENEW_UNDER} ticks, or stronger than what's there.
 */
final class WeatherEffects {
    private WeatherEffects() {
    }

    static boolean due(LivingEntity living, Holder<MobEffect> effect, int amplifier) {
        MobEffectInstance now = living.getEffect(effect);
        return now == null || now.getAmplifier() < amplifier
                || now.getAmplifier() == amplifier && !now.isInfiniteDuration() && WeatherRules.renew(now.getDuration());
    }
}
