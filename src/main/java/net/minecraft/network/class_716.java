package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.listener.PacketListener;

public class class_716 extends Packet {
    public float field_2625;
    public int field_2626;
    public int field_2627;

    public class_716() {
    }

    public class_716(float var1, int var2, int var3) {
        this.field_2625 = var1;
        this.field_2626 = var2;
        this.field_2627 = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_2625 = var1.readFloat();
        this.field_2627 = var1.readShort();
        this.field_2626 = var1.readShort();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeFloat(this.field_2625);
        var1.writeShort(this.field_2627);
        var1.writeShort(this.field_2626);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onExperienceBarUpdate(this);
    }

    @Override
    public int getSize() {
        return 4;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }

    @Override
    public boolean canApplyAsync() {
        return true;
    }
}

