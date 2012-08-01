package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlayerInteractEntityC2SPacket extends Packet {
    public int playerId;
    public int targetId;
    public int type;

    public PlayerInteractEntityC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(int var1, int var2, int var3) {
        this.playerId = var1;
        this.targetId = var2;
        this.type = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.playerId = var1.readInt();
        this.targetId = var1.readInt();
        this.type = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.playerId);
        var1.writeInt(this.targetId);
        var1.writeByte(this.type);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerInteractEntity(this);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

