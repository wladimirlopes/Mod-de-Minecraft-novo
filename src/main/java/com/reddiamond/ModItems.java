package com.reddiamond;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RedDiamondMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RedDiamondMod.MODID);

    private static Item.Properties epic() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant();
    }

    public static final RegistryObject<Item> RED_DIAMOND = ITEMS.register("red_diamond", () -> new RedDiamondItem(epic()));
    public static final RegistryObject<Item> RED_WINGS = ITEMS.register("red_wings", () -> new RedWingsItem(epic()));

    public static final RegistryObject<Item> RED_HELMET = ITEMS.register("red_helmet",
            () -> new RedArmorItem(ModArmorMaterial.RED_DIAMOND, ArmorItem.Type.HELMET, epic()));
    public static final RegistryObject<Item> RED_CHESTPLATE = ITEMS.register("red_chestplate",
            () -> new RedArmorItem(ModArmorMaterial.RED_DIAMOND, ArmorItem.Type.CHESTPLATE, epic()));
    public static final RegistryObject<Item> RED_LEGGINGS = ITEMS.register("red_leggings",
            () -> new RedArmorItem(ModArmorMaterial.RED_DIAMOND, ArmorItem.Type.LEGGINGS, epic()));
    public static final RegistryObject<Item> RED_BOOTS = ITEMS.register("red_boots",
            () -> new RedArmorItem(ModArmorMaterial.RED_DIAMOND, ArmorItem.Type.BOOTS, epic()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.reddiamond"))
            .icon(() -> new ItemStack(RED_DIAMOND.get()))
            .displayItems((params, out) -> {
                out.accept(RED_DIAMOND.get());
                out.accept(RED_WINGS.get());
                out.accept(RED_HELMET.get());
                out.accept(RED_CHESTPLATE.get());
                out.accept(RED_LEGGINGS.get());
                out.accept(RED_BOOTS.get());
            })
            .build());

    private ModItems() {}
}
