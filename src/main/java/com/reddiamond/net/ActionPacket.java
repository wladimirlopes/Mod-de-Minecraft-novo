package com.reddiamond.net;

import com.reddiamond.BondManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor. 0 força, 1 resistência, 2 agilidade, 3 armadura, 4 impulso das asas. */
public class ActionPacket {
    public final int action;

    public ActionPacket(int action) {
        this.action = action;
    }

    public ActionPacket(FriendlyByteBuf b) {
        this.action = b.readByte();
    }

    public void encode(FriendlyByteBuf b) {
        b.writeByte(action);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null) BondManager.handleAction(sender, action);
    }
}
