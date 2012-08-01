package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class PlayerInteractEntityPacket extends Packet {
    public int playerId;
    public int targetId;
    public int action;

    public PlayerInteractEntityPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityPacket(int var1, int var2, int var3) {
        this.playerId = var1;
        this.targetId = var2;
        this.action = var3;
    }

    @Override
    public void read(DataInputStream var1) {
        this.playerId = var1.readInt();
        this.targetId = var1.readInt();
        this.action = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.playerId);
        var1.writeInt(this.targetId);
        var1.writeByte(this.action);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleInteractEntity(this);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

