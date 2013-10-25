package net.minecraft.server.rcon;

import java.net.DatagramPacket;
import java.util.Date;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class class_811 {
    private long field_2952;
    private int field_2953;
    private byte[] field_2954;
    private byte[] field_2955;
    private String field_2956;

    public class_811(QueryResponseHandler var1, DatagramPacket var2) {
        this.field_2951 = var1;
        this.field_2952 = new Date().getTime();
        byte[] var3 = var2.getData();
        this.field_2954 = new byte[4];
        this.field_2954[0] = var3[3];
        this.field_2954[1] = var3[4];
        this.field_2954[2] = var3[5];
        this.field_2954[3] = var3[6];
        this.field_2956 = new String(this.field_2954);
        this.field_2953 = new Random().nextInt(16777216);
        this.field_2955 = String.format("\t%s%d\u0000", this.field_2956, this.field_2953).getBytes();
    }

    public Boolean method_2243(long var1) {
        return this.field_2952 < var1;
    }

    public int method_2242() {
        return this.field_2953;
    }

    public byte[] method_2244() {
        return this.field_2955;
    }

    public byte[] method_2245() {
        return this.field_2954;
    }
}

