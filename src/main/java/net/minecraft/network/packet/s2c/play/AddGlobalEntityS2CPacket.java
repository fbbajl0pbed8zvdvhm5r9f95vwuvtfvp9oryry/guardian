package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddGlobalEntityS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int type;

    public AddGlobalEntityS2CPacket() {
    }

    public AddGlobalEntityS2CPacket(Entity var1) {
        this.id = var1.getNetworkId();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        if (var1 instanceof LightningBoltEntity) {
            this.type = 1;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.type = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.type);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleAddGlobalEntity(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, type=%d, x=%.2f, y=%.2f, z=%.2f", this.id, this.type, this.x / 32.0F, this.y / 32.0F, this.z / 32.0F);
    }
}

