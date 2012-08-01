package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class PlayerMovementActionPacket extends Packet {
    public int id;
    public int action;

    public PlayerMovementActionPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionPacket(Entity var1, int var2) {
        this.id = var1.networkId;
        this.action = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.action = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.action);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerMovementAction(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

