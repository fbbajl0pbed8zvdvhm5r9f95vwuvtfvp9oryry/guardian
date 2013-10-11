package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class SignUpdateC2SPacket extends Packet {
    private int x;
    private int y;
    private int z;
    private String[] lines;

    public SignUpdateC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SignUpdateC2SPacket(int var1, int var2, int var3, String[] var4) {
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

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleSignUpdate(this);
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public String[] getLines() {
        return this.lines;
    }
}

