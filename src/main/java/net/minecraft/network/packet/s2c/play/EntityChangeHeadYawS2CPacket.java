package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityChangeHeadYawS2CPacket extends Packet {
    public int id;
    public byte headYaw;

    public EntityChangeHeadYawS2CPacket() {
    }

    public EntityChangeHeadYawS2CPacket(int var1, byte var2) {
        this.id = var1;
        this.headYaw = var2;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.headYaw = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.headYaw);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityChangeHeadYaw(this);
    }

    @Override
    public int getSize() {
        return 5;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        EntityChangeHeadYawS2CPacket var2 = (EntityChangeHeadYawS2CPacket)var1;
        return var2.id == this.id;
    }

    @Override
    public boolean canApplyAsync() {
        return true;
    }
}

