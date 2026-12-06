package io.github.hammerknife404.dreadpatch.world;

import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A bed blowing up in the Dreadlands leaves rimefire where it would leave fire (0.98.24, the owner:
 * "When beds explode it leaves rimefire instead of normal fire"). Beds don't work there ({@code bed_works} false), so
 * sleeping in one blows it up as in the Nether, and vanilla sets fire to some of what it blew open. Those blocks are
 * noted as it goes off (vanilla lights them straight after, in the same call) and, at the end of that tick, whatever fire
 * is in them is put out and rimefire lit in its place where rimefire can stand. Respawn anchors work there since 1.0.17,
 * so only a bed's now (an anchor's explosion has the same source, and would be caught too).
 */
public final class DreadBeds {
    /** Each level's blocks a bad respawn point blew open this tick. */
    private static final Map<ServerLevel, List<BlockPos>> BLOWN = new WeakHashMap<>();

    private DreadBeds() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadBeds::onDetonate);
        gameBus.addListener(DreadBeds::onLevelTick);
    }

    private static void onDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !Dreadlands.is(level) || !badRespawnPoint(event.getExplosion())) {
            return;
        }
        BLOWN.computeIfAbsent(level, l -> new ArrayList<>()).addAll(event.getAffectedBlocks());
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        List<BlockPos> blown = BLOWN.remove(level);
        if (blown == null) {
            return;
        }
        BlockState rimefire = ModRegistries.RIMEFIRE.get().defaultBlockState();
        for (BlockPos pos : blown) {
            if (level.getBlockState(pos).getBlock() instanceof BaseFireBlock) {
                level.setBlock(pos, rimefire.canSurvive(level, pos) ? rimefire : Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_ALL);
            }
        }
    }

    /** Explosion's damage source (it has no getter), or null if it couldn't be found. */
    private static Field source;
    private static boolean looked;

    /** Whether {@code explosion} is a bed's or a respawn anchor's going off where it can't be used. */
    static boolean badRespawnPoint(Explosion explosion) {
        if (!looked) {
            looked = true;
            try {
                source = ObfuscationReflectionHelper.findField(Explosion.class, "damageSource");
            } catch (RuntimeException e) {
                DreadPatch.LOGGER.warn("Dread Patch: beds blowing up in the Dreadlands leave plain fire: {}", e.toString());
            }
        }
        try {
            return source != null && source.get(explosion) instanceof DamageSource damage && damage.is(DamageTypes.BAD_RESPAWN_POINT);
        } catch (IllegalAccessException e) {
            return false;
        }
    }
}
