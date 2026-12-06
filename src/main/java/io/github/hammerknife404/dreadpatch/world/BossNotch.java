package io.github.hammerknife404.dreadpatch.world;

import com.iafenvoy.iceandfire.entity.DreadQueenEntity;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.client.BossNotchClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.UUID;

/**
 * A notch at half on the queen's and Syndrigossa's boss bars (1.0.12, the owner: "Give Sindragossa's health bar a notch or
 * indicator thats subtle to indicate her 50% hp mark, same with the Queen"). A boss bar carries nothing to mark it by, and the
 * queen's is Ice and Fire's own ({@code DreadQueenEntity.bossInfo}, private: read by reflection), so as each begins to show to a
 * player, their client is told its bar's id ({@link Notched}); {@code client/BossNotchClient} draws the notch on those.
 */
public final class BossNotch {
    /** To a client: the boss bar with this id is one of ours, to be notched. */
    public record Notched(UUID bar) implements CustomPacketPayload {
        public static final Type<Notched> TYPE = new Type<>(DreadPatch.id("boss_notch"));
        public static final StreamCodec<ByteBuf, Notched> CODEC = UUIDUtil.STREAM_CODEC.map(Notched::new, Notched::bar);

        @Override
        public Type<Notched> type() {
            return TYPE;
        }
    }

    @Nullable
    private static Field queenBar;
    private static boolean looked;

    private BossNotch() {
    }

    public static void register(IEventBus modBus) {
        // Played only to a client, so a dedicated server never loads the client class.
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToClient(Notched.TYPE, Notched.CODEC, (payload, context) -> BossNotchClient.notch(payload.bar())));
    }

    /** Tells {@code player}'s client that {@code bar} is to be notched. */
    public static void send(ServerPlayer player, @Nullable ServerBossEvent bar) {
        if (bar != null) {
            PacketDistributor.sendToPlayer(player, new Notched(bar.getId()));
        }
    }

    /** Ice and Fire's boss bar on {@code queen}, if it can be read. */
    @Nullable
    public static ServerBossEvent queenBar(DreadQueenEntity queen) {
        if (!looked) {
            looked = true;
            try {
                Field field = DreadQueenEntity.class.getDeclaredField("bossInfo");
                field.setAccessible(true);
                queenBar = field;
            } catch (ReflectiveOperationException | RuntimeException e) {
                DreadPatch.LOGGER.warn("Can't read Ice and Fire's Dread Queen boss bar; it won't be notched", e);
            }
        }
        try {
            return queenBar == null ? null : (ServerBossEvent) queenBar.get(queen);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
