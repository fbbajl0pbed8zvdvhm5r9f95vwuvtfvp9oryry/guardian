package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class SignUpdatePacket extends Packet {
    public int x;
    public int y;
    public int z;
    public String[] lines;

    public SignUpdatePacket() {
        this.shouldDelay = true;
    }

    public SignUpdatePacket(int var1, int var2, int var3, String[] var4) {
        this.shouldDelay = true;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.lines = new String[]{var4[0], var4[1], var4[2], var4[3]};
    }

    @Override
    public void read(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.lines = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.lines[var2] = readString(var1, 15);
        }
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);

        for (int var2 = 0; var2 < 4; var2++) {
            writeString(this.lines[var2], var1);
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleSignBlockEntityUpdate(this);
    }

    @Override
    public int getSize() {
        int var1 = 0;

        for (int var2 = 0; var2 < 4; var2++) {
            var1 += this.lines[var2].length();
        }

        return var1;
    }
}

