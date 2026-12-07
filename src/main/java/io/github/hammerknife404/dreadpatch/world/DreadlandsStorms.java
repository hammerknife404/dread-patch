package io.github.hammerknife404.dreadpatch.world;

import com.iafenvoy.iceandfire.entity.util.IDreadMob;
import io.github.hammerknife404.dreadpatch.DreadPatchConfig;
import io.github.hammerknife404.dreadpatch.effect.RimefrostEffect;
import io.github.hammerknife404.dreadpatch.item.DreadRegalia;
import io.github.hammerknife404.dreadpatch.magic.RegaliaBonuses;
import io.github.hammerknife404.dreadpatch.magic.StormRules;
import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The Dreadlands' storms (0.48.0), on the server: while it snows there (the overworld's rain, read
 * through), everyone under the open sky but the Dread is slowed by Rimefrost; no damage. In thunder,
 * lightning strikes round players ({@link StormRules#STRIKE_ONE_IN}) and leaves a patch of rimefire
 * ({@link io.github.hammerknife404.dreadpatch.block.RimefireBlock}). The fog is the client's
 * ({@code DreadlandsClient}). Powder snow drifts into patches on open snow ({@link #drift}; 1.0.25).
 */
public final class DreadlandsStorms {
    private DreadlandsStorms() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadlandsStorms::onLevelTick);
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !Dreadlands.is(level) || !level.isRaining()) {
            return;
        }
        if (level.getGameTime() % 20 == 0) {
            chill(level);
            int oneIn = StormRules.driftOneIn(DreadPatchConfig.stormPowderSnowOneIn(), level.isThundering());
            if (oneIn > 0) {
                RandomSource random = level.getRandom();
                for (ServerPlayer player : level.players()) {
                    if (!player.isSpectator() && random.nextInt(oneIn) == 0) {
                        double angle = random.nextDouble() * Math.PI * 2.0;
                        double far = StormRules.DRIFT_NEAR + random.nextDouble() * (StormRules.DRIFT_FAR - StormRules.DRIFT_NEAR);
                        drift(level, BlockPos.containing(player.getX() + Math.cos(angle) * far, 0.0, player.getZ() + Math.sin(angle) * far));
                    }
                }
            }
        }
        if (level.isThundering()) {
            RandomSource random = level.getRandom();
            for (ServerPlayer player : level.players()) {
                if (!player.isSpectator() && random.nextInt(StormRules.STRIKE_ONE_IN) == 0) {
                    int x = player.getBlockX() + random.nextInt(2 * StormRules.STRIKE_RANGE + 1) - StormRules.STRIKE_RANGE;
                    int z = player.getBlockZ() + random.nextInt(2 * StormRules.STRIKE_RANGE + 1) - StormRules.STRIKE_RANGE;
                    if (level.hasChunk(x >> 4, z >> 4)) {
                        strike(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z)));
                    }
                }
            }
        }
    }

    /** Rimefrost on every living thing under the open sky, but the Dread. */
    private static void chill(ServerLevel level) {
        // A copy, as the whiteout's (0.98.23): nothing here should add an entity, but a listener on an effect might.
        List<Entity> all = new ArrayList<>();
        level.getAllEntities().forEach(all::add);
        for (Entity entity : all) {
            if (entity instanceof LivingEntity living && living.isAlive() && !(living instanceof IDreadMob) && !living.isSpectator() && exposed(level, living)) {
                int level0 = level.isThundering() ? RimefrostEffect.HEAVY : 0;
                // Her full regalia eases it a step (0.58.0, the owner): thunder as plain snow, plain snow not at all.
                if (DreadPatchConfig.regaliaEasesWeather()
                        && RegaliaBonuses.fullSet(DreadRegalia.pieces(living))) {
                    level0--;
                }
                if (level0 >= 0 && WeatherEffects.due(living, ModRegistries.RIMEFROST, level0)) {
                    living.addEffect(new MobEffectInstance(ModRegistries.RIMEFROST, StormRules.RIMEFROST_TICKS, level0, true, true));
                }
            }
        }
    }

    /** Whether the open sky is over its head. */
    public static boolean exposed(ServerLevel level, LivingEntity living) {
        return level.canSeeSky(BlockPos.containing(living.getX(), living.getEyeY(), living.getZ()));
    }

    /**
     * Lightning at {@code at}: a bolt (seen and heard; it strikes those round it as lightning does, but
     * sets no fire of its own) and a rimefire patch where it struck.
     */
    public static void strike(ServerLevel level, BlockPos at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) {
            return;
        }
        bolt.moveTo(Vec3.atBottomCenterOf(at));
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
        AABB reach = new AABB(at.getX() - 3.0, at.getY() - 3.0, at.getZ() - 3.0, at.getX() + 4.0, at.getY() + 9.0, at.getZ() + 4.0);
        for (Entity struck : level.getEntities(bolt, reach, Entity::isAlive)) {
            if (!(struck instanceof IDreadMob)) {
                struck.thunderHit(level, bolt);
            }
        }
        ignite(level, at);
    }

    /** The snow block on top of the column at {@code x}, {@code z} under the open sky (under a snow layer or none), or null. */
    private static BlockPos openSnow(ServerLevel level, int x, int z) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z)).below();
        if (level.getBlockState(top).is(Blocks.SNOW)) {
            top = top.below();
        }
        return level.getBlockState(top).is(Blocks.SNOW_BLOCK) && level.canSeeSky(top.above()) ? top : null;
    }

    /**
     * A drift of powder snow round the column at {@code at} (its height ignored), on open snow blocks, a block deep, their
     * snow layers gone (none lies on powder snow); not within {@link StormRules#DRIFT_SPACING} of other powder snow, nor in a
     * chunk not loaded. How many blocks took.
     */
    public static int drift(ServerLevel level, BlockPos at) {
        if (!level.hasChunkAt(at)) {
            return 0;
        }
        BlockPos middle = openSnow(level, at.getX(), at.getZ());
        if (middle == null) {
            return 0;
        }
        int spacing = StormRules.DRIFT_SPACING;
        for (BlockPos near : BlockPos.betweenClosed(middle.offset(-spacing, -3, -spacing), middle.offset(spacing, 3, spacing))) {
            if (level.getBlockState(near).is(Blocks.POWDER_SNOW)) {
                return 0;
            }
        }
        int laid = 0;
        for (int[] cell : StormRules.drift(new Random(level.getRandom().nextLong()))) {
            BlockPos snow = openSnow(level, middle.getX() + cell[0], middle.getZ() + cell[1]);
            if (snow != null && Math.abs(snow.getY() - middle.getY()) <= 1 && level.hasChunkAt(snow)) {
                if (level.getBlockState(snow.above()).is(Blocks.SNOW)) {
                    level.setBlock(snow.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
                level.setBlock(snow, Blocks.POWDER_SNOW.defaultBlockState(), Block.UPDATE_ALL);
                laid++;
            }
        }
        return laid;
    }

    /** Lays a rimefire patch round {@code at} on whatever ground will hold it. How many blocks took. */
    public static int ignite(ServerLevel level, BlockPos at) {
        BlockState rimefire = ModRegistries.RIMEFIRE.get().defaultBlockState();
        int lit = 0;
        for (int[] cell : StormRules.patch(new Random(level.getRandom().nextLong()))) {
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos pos = at.offset(cell[0], dy, cell[1]);
                BlockState here = level.getBlockState(pos);
                if ((here.isAir() || here.canBeReplaced()) && here.getFluidState().isEmpty() && rimefire.canSurvive(level, pos)) {
                    level.setBlock(pos, rimefire, Block.UPDATE_ALL);
                    lit++;
                    break;
                }
            }
        }
        return lit;
    }
}
