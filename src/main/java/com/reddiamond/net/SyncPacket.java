package com.reddiamond.net;

import com.reddiamond.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: estado da conexão, recargas e armadura. */
public class SyncPacket {
    public final int points;
    public final int[] cd; // recarga restante (ticks): força, resistência, agilidade, armadura
    public final int armorLeft;
    public final boolean has;
    public final boolean open;

    public SyncPacket(int points, int[] cd, int armorLeft, boolean has, boolean open) {
        this.points = points;
        this.cd = cd;
        this.armorLeft = armorLeft;
        this.has = has;
        this.open = open;
    }

    public SyncPacket(net.minecraft.network.FriendlyByteBuf b) {
        this.points = b.readInt();
        this.cd = new int[4];
        for (int i = 0; i < 4; i++) this.cd[i] = b.readInt();
        this.armorLeft = b.readInt();
        this.has = b.readBoolean();
        this.open = b.readBoolean();
    }

    public void encode(FriendlyByteBuf b) {
        b.writeInt(points);
        for (int i = 0; i < 4; i++) b.writeInt(cd[i]);
        b.writeInt(armorLeft);
        b.writeBoolean(has);
        b.writeBoolean(open);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.onSync(this));
    }
}
