package net.minecraft;

import java.net.DatagramPacket;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Random;
import net.minecraft.server.rcon.QueryResponseHandler;

class class_3364$class_3365 {
    private final long field_14459;
    private final int field_14458;
    private final byte[] field_14460;
    private final byte[] field_14461;
    private final String field_14462;

    public class_3364$class_3365(QueryResponseHandler var1, DatagramPacket datagramPacket) {
        this.field_14463 = var1;
        this.field_14459 = new Date().getTime();
        byte[] bs = datagramPacket.getData();
        this.field_14460 = new byte[4];
        this.field_14460[0] = bs[3];
        this.field_14460[1] = bs[4];
        this.field_14460[2] = bs[5];
        this.field_14460[3] = bs[6];
        this.field_14462 = new String(this.field_14460, StandardCharsets.UTF_8);
        this.field_14458 = new Random().nextInt(16777216);
        this.field_14461 = String.format("\t%s%d\u0000", this.field_14462, this.field_14458).getBytes(StandardCharsets.UTF_8);
    }

    public Boolean method_14755(long l) {
        return this.field_14459 < l;
    }

    public int method_14756() {
        return this.field_14458;
    }

    public byte[] method_14757() {
        return this.field_14461;
    }

    public byte[] method_14758() {
        return this.field_14460;
    }
}

