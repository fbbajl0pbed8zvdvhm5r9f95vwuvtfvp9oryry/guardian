package net.minecraft.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.listener.PacketListener;

public class class_651 extends Packet {
    private String field_2416;
    private int field_2417;
    private int field_2418;
    private boolean field_2419;
    private int field_2420;
    private boolean field_5272;

    public class_651() {
    }

    @Environment(EnvType.CLIENT)
    public class_651(String var1, int var2, int var3, boolean var4, int var5, boolean var6) {
        this.field_2416 = var1;
        this.field_2417 = var2;
        this.field_2418 = var3;
        this.field_2419 = var4;
        this.field_2420 = var5;
        this.field_5272 = var6;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.field_2416 = getString(var1, 7);
        this.field_2417 = var1.readByte();
        byte var2 = var1.readByte();
        this.field_2418 = var2 & 7;
        this.field_2419 = (var2 & 8) == 8;
        this.field_2420 = var1.readByte();
        this.field_5272 = var1.readBoolean();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.field_2416, var1);
        var1.writeByte(this.field_2417);
        var1.writeByte(this.field_2418 | (this.field_2419 ? 1 : 0) << 3);
        var1.writeByte(this.field_2420);
        var1.writeBoolean(this.field_5272);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.method_1860(this);
    }

    @Override
    public int getSize() {
        return 7;
    }

    public String method_1802() {
        return this.field_2416;
    }

    public int method_1803() {
        return this.field_2417;
    }

    public int method_1804() {
        return this.field_2418;
    }

    public boolean method_1805() {
        return this.field_2419;
    }

    public int method_1806() {
        return this.field_2420;
    }

    public boolean method_4390() {
        return this.field_5272;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }
}

