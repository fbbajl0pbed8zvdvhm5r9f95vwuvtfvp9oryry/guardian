package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;

public class PlayerMovementActionPacket extends Packet {
    public int id;
    public int action;
    public int data;

    public PlayerMovementActionPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionPacket(Entity var1, int var2) {
        this(var1, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionPacket(Entity var1, int var2, int var3) {
        this.id = var1.networkId;
        this.action = var2;
        this.data = var3;
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.action = var1.readByte();
        this.data = var1.readInt();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.action);
        var1.writeInt(this.data);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerMovementAction(this);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

