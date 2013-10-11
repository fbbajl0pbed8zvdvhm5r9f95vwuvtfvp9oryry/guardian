package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class SignUpdateS2CPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private String[] lines;

    public SignUpdateS2CPacket() {
    }

    public SignUpdateS2CPacket(int var1, int var2, int var3, String[] var4) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.lines = new String[]{var4[0], var4[1], var4[2], var4[3]};
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.x = var1.readInt();
        this.y = var1.readShort();
        this.z = var1.readInt();
        this.lines = new String[4];

        for (int var2 = 0; var2 < 4; var2++) {
            this.lines[var2] = var1.readString(15);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.x);
        var1.writeShort(this.y);
        var1.writeInt(this.z);

        for (int var2 = 0; var2 < 4; var2++) {
            var1.writeString(this.lines[var2]);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSignBlockEntityUpdate(this);
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public String[] getLines() {
        return this.lines;
    }
}

