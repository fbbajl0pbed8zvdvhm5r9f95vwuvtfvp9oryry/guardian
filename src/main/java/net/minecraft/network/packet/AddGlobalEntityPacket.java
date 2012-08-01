package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.network.PacketHandler;
import net.minecraft.util.math.MathHelper;

public class AddGlobalEntityPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int type;

    public AddGlobalEntityPacket() {
    }

    public AddGlobalEntityPacket(Entity var1) {
        this.id = var1.networkId;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        if (var1 instanceof LightningBoltEntity) {
            this.type = 1;
        }
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.type = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.type);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleAddGlobalEntity(this);
    }

    @Override
    public int getSize() {
        return 17;
    }
}

