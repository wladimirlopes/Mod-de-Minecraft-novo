package com.reddiamond;

import com.reddiamond.net.Network;
import com.reddiamond.net.SyncPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

public final class BondManager {
    private BondManager() {}

    // ---- Ajustes de balanceamento (ticks: 20 = 1s) ----
    public static final int POWER_DURATION = 600;      // 30s de efeito
    public static final int POWER_COOLDOWN = 1800;     // 90s entre usos do mesmo poder
    public static final int ARMOR_DURATION = 1200;     // 60s de armadura
    public static final int ARMOR_COOLDOWN = 3600;     // 180s depois que acaba
    public static final int BOOST_COOLDOWN = 30;       // 1,5s entre impulsos
    public static final int BOOST_COOLDOWN_ARMOR = 15; // 0,75s com a armadura

    public static final String[] READY_KEYS = {"ReadyStr", "ReadyRes", "ReadySpd"};

    // ---- Atributos por estágio ----
    private static final Attribute[] ATTRS = {
            Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS,
            Attributes.KNOCKBACK_RESISTANCE, Attributes.MAX_HEALTH, Attributes.ATTACK_SPEED
    };
    private static final AttributeModifier.Operation[] OPS = {
            AttributeModifier.Operation.ADDITION, AttributeModifier.Operation.MULTIPLY_BASE,
            AttributeModifier.Operation.ADDITION, AttributeModifier.Operation.ADDITION,
            AttributeModifier.Operation.ADDITION, AttributeModifier.Operation.ADDITION,
            AttributeModifier.Operation.MULTIPLY_BASE
    };
    private static final UUID[] UUIDS = {
            UUID.fromString("a1b2c3d4-0001-4a5b-8c9d-0123456789a1"),
            UUID.fromString("a1b2c3d4-0002-4a5b-8c9d-0123456789a2"),
            UUID.fromString("a1b2c3d4-0003-4a5b-8c9d-0123456789a3"),
            UUID.fromString("a1b2c3d4-0004-4a5b-8c9d-0123456789a4"),
            UUID.fromString("a1b2c3d4-0005-4a5b-8c9d-0123456789a5"),
            UUID.fromString("a1b2c3d4-0006-4a5b-8c9d-0123456789a6"),
            UUID.fromString("a1b2c3d4-0007-4a5b-8c9d-0123456789a7")
    };
    //                                          dano  veloc  armad  tough  kbres  vida  atkspd
    private static final double[][] TABLE = {
            {1.0, 0.05, 1.0, 0.0, 0.05, 0.0, 0.00},   // estágio 1
            {2.5, 0.10, 3.0, 0.0, 0.15, 4.0, 0.05},   // estágio 2
            {3.5, 0.15, 4.0, 1.0, 0.25, 8.0, 0.10},   // estágio 3
            {5.0, 0.20, 6.0, 2.0, 0.40, 12.0, 0.15}   // estágio 4
    };

    private static final Map<UUID, Long> LAST_BOOST = new HashMap<>();

    // =====================================================================
    //  Tick principal (1x por segundo por jogador)
    // =====================================================================
    public static void secondTick(ServerPlayer p) {
        boolean has = hasDiamond(p);
        if (!has) {
            removeAttributes(p);
            if (armorActive(p)) endArmor(p);
            clearItems(p, s -> s.getItem() instanceof RedWingsItem);
            sync(p, false);
            return;
        }

        boolean first = false;
        if (!BondData.isBonded(p)) {
            BondData.setBonded(p, true);
            first = true;
        }
        BondData.setPoints(p, BondData.getPoints(p) + 1);
        int stage = BondData.stageFor(BondData.getPoints(p));
        int announced = BondData.getAnnounced(p);

        if (first) {
            BondData.setAnnounced(p, stage);
            Dialogue.speak(p, Dialogue.FIRST_CONTACT);
        } else if (stage > announced) {
            BondData.setAnnounced(p, stage);
            onStageUp(p, stage);
        } else if (stage < announced) {
            BondData.setAnnounced(p, stage); // rebaixado por comando
        }

        if (stage < 4 && armorActive(p)) endArmor(p);

        applyAttributes(p, stage);
        if (stage == 1) randomBlessing(p);
        if (stage >= 3) ensureWings(p);
        armorTick(p);
        dangerWatch(p, stage);
        if (p.getRandom().nextInt(150) == 0) {
            Dialogue.say(p, "idle", 1800, Dialogue.IDLE);
        }
        sync(p, first);
    }

    private static void onStageUp(ServerPlayer p, int stage) {
        switch (stage) {
            case 2 -> Dialogue.speak(p, Dialogue.STAGE_2);
            case 3 -> Dialogue.speak(p, Dialogue.STAGE_3);
            case 4 -> Dialogue.speak(p, Dialogue.STAGE_4);
            default -> { }
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 0.7F);
        if (p.level() instanceof ServerLevel sl) {
            sl.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.15F), 1.6F),
                    p.getX(), p.getY() + 1.0, p.getZ(), 40, 0.5, 0.8, 0.5, 0.02);
        }
    }

    // =====================================================================
    //  Inventário
    // =====================================================================
    public static boolean hasDiamond(Player p) {
        Item d = ModItems.RED_DIAMOND.get();
        Inventory inv = p.getInventory();
        for (ItemStack s : inv.items) if (s.is(d)) return true;
        for (ItemStack s : inv.offhand) if (s.is(d)) return true;
        for (ItemStack s : inv.armor) if (s.is(d)) return true;
        return false;
    }

    public static boolean hasWings(Player p) {
        Inventory inv = p.getInventory();
        for (ItemStack s : inv.items) if (s.getItem() instanceof RedWingsItem) return true;
        for (ItemStack s : inv.offhand) if (s.getItem() instanceof RedWingsItem) return true;
        for (ItemStack s : inv.armor) if (s.getItem() instanceof RedWingsItem) return true;
        return false;
    }

    public static void clearItems(Player p, Predicate<ItemStack> pred) {
        Inventory inv = p.getInventory();
        List<NonNullList<ItemStack>> lists = List.of(inv.items, inv.armor, inv.offhand);
        for (NonNullList<ItemStack> list : lists) {
            for (int i = 0; i < list.size(); i++) {
                if (pred.test(list.get(i))) list.set(i, ItemStack.EMPTY);
            }
        }
    }

    public static boolean isBoundItem(ItemStack s) {
        return s.getItem() instanceof RedWingsItem || s.getItem() instanceof RedArmorItem;
    }

    private static void ensureWings(ServerPlayer p) {
        if (armorActive(p) || hasWings(p)) return;
        ItemStack wings = new ItemStack(ModItems.RED_WINGS.get());
        if (p.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            p.setItemSlot(EquipmentSlot.CHEST, wings);
        } else if (!p.getInventory().add(wings)) {
            p.drop(wings, false);
        }
    }

    // =====================================================================
    //  Atributos
    // =====================================================================
    private static void applyAttributes(Player p, int stage) {
        double[] row = TABLE[stage - 1];
        for (int i = 0; i < ATTRS.length; i++) {
            AttributeInstance inst = p.getAttribute(ATTRS[i]);
            if (inst == null) continue;
            AttributeModifier cur = inst.getModifier(UUIDS[i]);
            double amt = row[i];
            if (amt == 0.0) {
                if (cur != null) inst.removeModifier(UUIDS[i]);
                continue;
            }
            if (cur != null && cur.getAmount() == amt) continue;
            if (cur != null) inst.removeModifier(UUIDS[i]);
            inst.addPermanentModifier(new AttributeModifier(UUIDS[i], "Red Diamond bond", amt, OPS[i]));
        }
    }

    private static void removeAttributes(Player p) {
        for (int i = 0; i < ATTRS.length; i++) {
            AttributeInstance inst = p.getAttribute(ATTRS[i]);
            if (inst != null && inst.getModifier(UUIDS[i]) != null) inst.removeModifier(UUIDS[i]);
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    // =====================================================================
    //  Estágio 1: bênçãos aleatórias
    // =====================================================================
    private static void randomBlessing(ServerPlayer p) {
        if (p.getRandom().nextInt(40) != 0) return;
        MobEffect[] pool = {MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_BOOST, MobEffects.DAMAGE_RESISTANCE,
                MobEffects.DIG_SPEED, MobEffects.REGENERATION, MobEffects.JUMP, MobEffects.NIGHT_VISION,
                MobEffects.ABSORPTION};
        MobEffect e = pool[p.getRandom().nextInt(pool.length)];
        p.addEffect(new MobEffectInstance(e, 300, 0, false, true));
        if (p.getRandom().nextInt(3) == 0) Dialogue.say(p, "blessing", 600, Dialogue.BLESSING);
    }

    // =====================================================================
    //  Ações vindas do cliente
    // =====================================================================
    public static void handleAction(ServerPlayer p, int action) {
        if (!hasDiamond(p)) return;
        switch (action) {
            case 0, 1, 2 -> usePower(p, action);
            case 3 -> activateArmor(p);
            case 4 -> boost(p);
            default -> { }
        }
    }

    private static MobEffect powerEffect(int i) {
        return switch (i) {
            case 0 -> MobEffects.DAMAGE_BOOST;
            case 1 -> MobEffects.DAMAGE_RESISTANCE;
            default -> MobEffects.MOVEMENT_SPEED;
        };
    }

    private static int powerAmplifier(int stage) {
        return stage >= 4 ? 2 : 1;
    }

    private static void usePower(ServerPlayer p, int i) {
        int stage = BondData.stageFor(BondData.getPoints(p));
        if (stage < 2) return;
        CompoundTag t = BondData.tag(p);
        long now = p.level().getGameTime();
        if (now < t.getLong(READY_KEYS[i])) {
            Dialogue.say(p, "notready", 100, Dialogue.NOT_READY);
            return;
        }
        p.addEffect(new MobEffectInstance(powerEffect(i), POWER_DURATION, powerAmplifier(stage), false, true));
        t.putLong(READY_KEYS[i], now + POWER_COOLDOWN);
        Dialogue.say(p, "power", 100, Dialogue.POWER_USED);
        sync(p, false);
    }

    private static void boost(ServerPlayer p) {
        int stage = BondData.stageFor(BondData.getPoints(p));
        if (stage < 3 || !p.isFallFlying()) return;
        long now = p.level().getGameTime();
        int cd = armorActive(p) ? BOOST_COOLDOWN_ARMOR : BOOST_COOLDOWN;
        Long last = LAST_BOOST.get(p.getUUID());
        if (last != null && now - last < cd) return;
        LAST_BOOST.put(p.getUUID(), now);

        // Mesma fórmula do foguete de fogos de artifício
        Vec3 look = p.getLookAngle();
        Vec3 m = p.getDeltaMovement();
        p.setDeltaMovement(m.add(
                look.x * 0.1 + (look.x * 1.5 - m.x) * 0.5,
                look.y * 0.1 + (look.y * 1.5 - m.y) * 0.5,
                look.z * 0.1 + (look.z * 1.5 - m.z) * 0.5));
        p.hurtMarked = true;

        p.level().playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.8F, 0.8F);
        if (p.level() instanceof ServerLevel sl) {
            Vec3 back = p.position().subtract(look.scale(0.8)).add(0, 0.9, 0);
            sl.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.15F), 1.6F),
                    back.x, back.y, back.z, 20, 0.25, 0.25, 0.25, 0.02);
            sl.sendParticles(ParticleTypes.FLAME, back.x, back.y, back.z, 8, 0.15, 0.15, 0.15, 0.03);
        }
    }

    // =====================================================================
    //  Estágio 4: armadura temporária
    // =====================================================================
    public static boolean armorActive(Player p) {
        return BondData.tag(p).getLong("ArmorUntil") > 0;
    }

    private static void activateArmor(ServerPlayer p) {
        int stage = BondData.stageFor(BondData.getPoints(p));
        if (stage < 4 || armorActive(p)) return;
        CompoundTag t = BondData.tag(p);
        long now = p.level().getGameTime();
        if (now < t.getLong("ReadyArmor")) {
            Dialogue.say(p, "notready", 100, Dialogue.NOT_READY);
            return;
        }
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Item[] items = {ModItems.RED_HELMET.get(), ModItems.RED_CHESTPLATE.get(),
                ModItems.RED_LEGGINGS.get(), ModItems.RED_BOOTS.get()};
        ListTag saved = new ListTag();
        for (int i = 0; i < slots.length; i++) {
            ItemStack old = p.getItemBySlot(slots[i]);
            if (!old.isEmpty()) {
                CompoundTag c = new CompoundTag();
                c.putString("Slot", slots[i].getName());
                c.put("Item", old.save(new CompoundTag()));
                saved.add(c);
            }
            p.setItemSlot(slots[i], new ItemStack(items[i]));
        }
        t.put("Saved", saved);
        t.putLong("ArmorUntil", now + ARMOR_DURATION);
        t.putLong("ReadyArmor", now + ARMOR_DURATION + ARMOR_COOLDOWN);
        applyArmorEffects(p, stage);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 0.8F);
        Dialogue.speak(p, Dialogue.ARMOR_ON);
        sync(p, false);
    }

    private static void applyArmorEffects(ServerPlayer p, int stage) {
        int amp = powerAmplifier(stage);
        for (int i = 0; i < 3; i++) {
            p.addEffect(new MobEffectInstance(powerEffect(i), 60, amp, true, false));
        }
    }

    private static void armorTick(ServerPlayer p) {
        if (!armorActive(p)) return;
        long now = p.level().getGameTime();
        if (now >= BondData.tag(p).getLong("ArmorUntil")) {
            endArmor(p);
        } else {
            applyArmorEffects(p, BondData.stageFor(BondData.getPoints(p)));
        }
    }

    public static void endArmor(ServerPlayer p) {
        CompoundTag t = BondData.tag(p);
        clearItems(p, s -> s.getItem() instanceof RedArmorItem);
        ListTag saved = t.getList("Saved", 10);
        for (int i = 0; i < saved.size(); i++) {
            CompoundTag c = saved.getCompound(i);
            EquipmentSlot slot = EquipmentSlot.byName(c.getString("Slot"));
            ItemStack st = ItemStack.of(c.getCompound("Item"));
            if (st.isEmpty()) continue;
            if (p.getItemBySlot(slot).isEmpty()) p.setItemSlot(slot, st);
            else p.getInventory().placeItemBackInInventory(st);
        }
        t.remove("Saved");
        t.putLong("ArmorUntil", 0L);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 0.8F);
        Dialogue.speak(p, Dialogue.ARMOR_OFF);
    }

    /** Usado ao morrer sem keepInventory: devolve a armadura original como drops e encerra o estado. */
    public static List<ItemStack> takeSavedForDeath(Player p) {
        CompoundTag t = BondData.tag(p);
        List<ItemStack> out = new ArrayList<>();
        ListTag saved = t.getList("Saved", 10);
        for (int i = 0; i < saved.size(); i++) {
            ItemStack st = ItemStack.of(saved.getCompound(i).getCompound("Item"));
            if (!st.isEmpty() && !(st.getItem() instanceof RedWingsItem)) out.add(st);
        }
        t.remove("Saved");
        t.putLong("ArmorUntil", 0L);
        return out;
    }

    // =====================================================================
    //  Avisos de perigo
    // =====================================================================
    private static void dangerWatch(ServerPlayer p, int stage) {
        if (!p.isAlive() || p.isCreative() || p.isSpectator()) return;
        var level = p.level();

        if (p.getHealth() <= 6.0F) Dialogue.say(p, "lowhp", 600, Dialogue.LOW_HP);

        if (nearLava(p)) {
            Dialogue.say(p, "lava", 300, Dialogue.LAVA);
        } else if (p.isOnFire()) {
            Dialogue.say(p, "fire", 300, Dialogue.FIRE);
        }

        if (!level.getEntitiesOfClass(Creeper.class, p.getBoundingBox().inflate(7)).isEmpty())
            Dialogue.say(p, "creeper", 400, Dialogue.CREEPER);

        if (!level.getEntitiesOfClass(Warden.class, p.getBoundingBox().inflate(24)).isEmpty())
            Dialogue.say(p, "warden", 1200, Dialogue.WARDEN);

        if (level.getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(10)).size() >= 4)
            Dialogue.say(p, "surround", 600, Dialogue.SURROUNDED);

        if (p.getFoodData().getFoodLevel() <= 6) Dialogue.say(p, "hunger", 1200, Dialogue.HUNGER);

        if (p.isEyeInFluid(FluidTags.WATER) && p.getAirSupply() < 60)
            Dialogue.say(p, "air", 200, Dialogue.AIR);

        if (p.fallDistance > 14.0F && !p.isFallFlying()) {
            Dialogue.say(p, "fall", 200, stage >= 3 ? Dialogue.FALL_WINGS : Dialogue.FALL);
        }
    }

    private static boolean nearLava(Player p) {
        BlockPos pos = p.blockPosition();
        for (BlockPos b : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 0, 1))) {
            if (p.level().getFluidState(b).is(FluidTags.LAVA)) return true;
        }
        return false;
    }

    // =====================================================================
    //  Sincronização com o cliente
    // =====================================================================
    public static void sync(ServerPlayer p, boolean open) {
        long now = p.level().getGameTime();
        CompoundTag t = BondData.tag(p);
        int[] cd = new int[4];
        for (int i = 0; i < 3; i++) cd[i] = (int) Math.max(0, t.getLong(READY_KEYS[i]) - now);
        cd[3] = (int) Math.max(0, t.getLong("ReadyArmor") - now);
        int armorLeft = armorActive(p) ? (int) Math.max(0, t.getLong("ArmorUntil") - now) : 0;
        Network.CH.send(PacketDistributor.PLAYER.with(() -> p),
                new SyncPacket(BondData.getPoints(p), cd, armorLeft, hasDiamond(p), open));
    }

    public static void forget(UUID id) {
        LAST_BOOST.remove(id);
        Dialogue.clear(id);
    }
}
