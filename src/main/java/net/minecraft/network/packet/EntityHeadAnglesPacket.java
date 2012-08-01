package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class EntityHeadAnglesPacket extends Packet {
    public int id;
    public byte headYaw;

    public EntityHeadAnglesPacket() {
    }

    public EntityHeadAnglesPacket(int var1, byte var2) {
        this.id = var1;
        this.headYaw = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.headYaw = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.headYaw);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityHeadAngles(this);
    }

    @Override
    public int getSize() {
        return 5;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        EntityHeadAnglesPacket var2 = (EntityHeadAnglesPacket)var1;
        return var2.id == this.id;
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

