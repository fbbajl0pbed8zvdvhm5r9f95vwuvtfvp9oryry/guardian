package net.minecraft.server.rcon;

import java.net.DatagramPacket;
import java.util.Date;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class QueryResponseHandler__Query {
    private long startTime;
    private int id;
    private byte[] messageBytes;
    private byte[] replyBuf;
    private String message;

    public QueryResponseHandler__Query(QueryResponseHandler var1, DatagramPacket var2) {
        this.queryResponseHandler = var1;
        this.startTime = new Date().getTime();
        byte[] var3 = var2.getData();
        this.messageBytes = new byte[4];
        this.messageBytes[0] = var3[3];
        this.messageBytes[1] = var3[4];
        this.messageBytes[2] = var3[5];
        this.messageBytes[3] = var3[6];
        this.message = new String(this.messageBytes);
        this.id = new Random().nextInt(16777216);
        this.replyBuf = String.format("\t%s%d\u0000", this.message, this.id).getBytes();
    }

    public Boolean startedBefore(long var1) {
        return this.startTime < var1;
    }

    public int getId() {
        return this.id;
    }

    public byte[] getReplyBuf() {
        return this.replyBuf;
    }

    public byte[] getMessageBytes() {
        return this.messageBytes;
    }
}

