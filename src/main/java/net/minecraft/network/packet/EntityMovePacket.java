package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class EntityMovePacket extends Packet {
    public int id;
    public byte dx;
    public byte dy;
    public byte dz;
    public byte yaw;
    public byte pitch;
    public boolean hasAngles = false;

    public EntityMovePacket() {
    }

    public EntityMovePacket(int var1) {
        this.id = var1;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityMove(this);
    }

    @Override
    public int getSize() {
        return 4;
    }

    @Override
    public String toString() {
        return "Entity_" + super.toString();
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        EntityMovePacket var2 = (EntityMovePacket)var1;
        return var2.id == this.id;
    }
}

