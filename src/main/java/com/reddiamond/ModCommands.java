package com.reddiamond;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Comandos de teste (requer OP): /reddiamond stage <1-4> | points <segundos> | reset */
@Mod.EventBusSubscriber(modid = RedDiamondMod.MODID)
public final class ModCommands {
    private ModCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("reddiamond")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("stage")
                        .then(Commands.argument("n", IntegerArgumentType.integer(1, 4)).executes(c -> {
                            int n = IntegerArgumentType.getInteger(c, "n");
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            BondData.setPoints(p, BondData.THRESHOLDS[n - 1]);
                            BondManager.secondTick(p);
                            c.getSource().sendSuccess(() -> Component.literal("Estágio definido: " + n), false);
                            return 1;
                        })))
                .then(Commands.literal("points")
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(0)).executes(c -> {
                            int s = IntegerArgumentType.getInteger(c, "seconds");
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            BondData.setPoints(p, s);
                            BondManager.secondTick(p);
                            c.getSource().sendSuccess(() -> Component.literal("Pontos de conexão: " + s + "s"), false);
                            return 1;
                        })))
                .then(Commands.literal("reset").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    if (BondManager.armorActive(p)) BondManager.endArmor(p);
                    p.getPersistentData().remove(BondData.KEY);
                    BondManager.clearItems(p, BondManager::isBoundItem);
                    BondManager.secondTick(p);
                    c.getSource().sendSuccess(() -> Component.literal("Conexão reiniciada."), false);
                    return 1;
                })));
    }
}
