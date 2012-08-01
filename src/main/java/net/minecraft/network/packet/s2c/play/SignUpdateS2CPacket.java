package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class SignUpdateS2CPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public String[] text;

    public SignUpdateS2CPacket() {
        this.affectsWorld = true;
    }

    public SignUpdateS2CPacket(int var1, int var2, int var3, String[] var4) {
        this.affectsWorld = true;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.text = new String[]{var4[0], var4[1], var4[2], var4[3]};
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.text = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.text[var2] = getString(var1, 15);
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);

        for (int var2 = 0; var2 < 4; var2++) {
            putString(this.text[var2], var1);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onSignUpdate(this);
    }

    @Override
    public int getSize() {
        int var1 = 0;

        for (int var2 = 0; var2 < 4; var2++) {
            var1 += this.text[var2].length();
        }

        return var1;
    }
}

