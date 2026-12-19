package com.reddiamond;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RedDiamondMod.MODID)
public final class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER) return;
        if (!(e.player instanceof ServerPlayer p)) return;
        if (p.tickCount % 20 != 0) return;
        BondManager.secondTick(p);
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        e.getDrops().removeIf(d -> BondManager.isBoundItem(d.getItem()));
        if (BondManager.armorActive(p)) {
            for (ItemStack s : BondManager.takeSavedForDeath(p)) {
                e.getDrops().add(new ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), s));
            }
        }
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent e) {
        if (BondManager.isBoundItem(e.getEntity().getItem())) {
            e.setCanceled(true); // asas e armadura não podem ser jogadas fora
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        CompoundTag old = e.getOriginal().getPersistentData();
        if (old.contains(BondData.KEY, 10)) {
            e.getEntity().getPersistentData().put(BondData.KEY, old.getCompound(BondData.KEY).copy());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        BondManager.forget(e.getEntity().getUUID());
    }
}
