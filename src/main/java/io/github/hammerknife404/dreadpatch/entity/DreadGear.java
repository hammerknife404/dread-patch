package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import io.github.hammerknife404.dreadpatch.item.DreadBanner;
import io.github.hammerknife404.dreadpatch.magic.DreadGearRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * The Dread's shields and back banners ({@link DreadGearRules}, 0.99.0): rolled once, the first time a thrall, lich or
 * knight joins a world (marked {@link #ROLLED} in its persistent data, so a reload doesn't roll again). A shield goes in an
 * empty off hand; a banner in the body slot (a horse's armour's, unused by them), which a mob sends its watchers as any
 * equipment, and which the client draws on its back ({@code client/DreadBanners}). Dropped now and then as any equipment.
 */
public final class DreadGear {
    static final String ROLLED = "dreadpatch:gear_rolled";

    private DreadGear() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadGear::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob carrier && (carrier instanceof DreadKnightEntity || carrier instanceof DreadLichEntity)
                && carrier.getItemBySlot(EquipmentSlot.BODY).getItem() instanceof BannerItem) {
            carrier.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
        }
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)
                || !(mob instanceof DreadThrallEntity || mob instanceof DreadLichEntity || mob instanceof DreadKnightEntity)
                || mob.getPersistentData().getBoolean(ROLLED)) {
            return;
        }
        mob.getPersistentData().putBoolean(ROLLED, true);
        int shield = mob instanceof DreadThrallEntity ? DreadGearRules.THRALL_SHIELD_ONE_IN : mob instanceof DreadLichEntity ? DreadGearRules.LICH_SHIELD_ONE_IN : 0;
        if (mob.getOffhandItem().isEmpty() && DreadGearRules.comesUp(shield, mob.getRandom().nextDouble())) {
            mob.setItemSlot(EquipmentSlot.OFFHAND, DreadBanner.shield(mob.registryAccess()));
        }
        // No back banners for now (0.99.1, the owner: "remove the banner carrying for now on all dread mobs"): none rolled,
        // and one given in 0.99.0 taken off as it joins.
    }
}
