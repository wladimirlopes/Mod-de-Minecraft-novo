package com.reddiamond;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

/** Peças da Armadura Rubra (temporária). O peitoral também funciona como asas (elytra). */
public class RedArmorItem extends ArmorItem {
    public RedArmorItem(ArmorMaterial material, ArmorItem.Type type, Properties props) {
        super(material, type, props);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return 0; // indestrutível
    }

    @Override
    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return getType() == ArmorItem.Type.CHESTPLATE;
    }

    @Override
    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        return getType() == ArmorItem.Type.CHESTPLATE;
    }
}
