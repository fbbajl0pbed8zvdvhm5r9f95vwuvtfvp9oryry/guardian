package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class LoginPacket extends Packet {
    public int gameVersion = 0;
    public WorldGeneratorType generatorType;
    public boolean hardcore;
    public WorldSettings__GameMode gameMode;
    public int dimension;
    public byte difficulty;
    public byte worldHeight;
    public byte maxPlayerCount;

    public LoginPacket() {
    }

    public LoginPacket(int var1, WorldGeneratorType var2, WorldSettings__GameMode var3, boolean var4, int var5, int var6, int var7, int var8) {
        this.gameVersion = var1;
        this.generatorType = var2;
        this.dimension = var5;
        this.difficulty = (byte)var6;
        this.gameMode = var3;
        this.worldHeight = (byte)var7;
        this.maxPlayerCount = (byte)var8;
        this.hardcore = var4;
    }

    @Override
    public void read(DataInputStream var1) {
        this.gameVersion = var1.readInt();
        String var2 = readString(var1, 16);
        this.generatorType = WorldGeneratorType.byKey(var2);
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }

        int var3 = var1.readByte();
        this.hardcore = (var3 & 8) == 8;
        var3 &= -9;
        this.gameMode = WorldSettings__GameMode.byId(var3);
        this.dimension = var1.readByte();
        this.difficulty = var1.readByte();
        this.worldHeight = var1.readByte();
        this.maxPlayerCount = var1.readByte();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.gameVersion);
        writeString(this.generatorType == null ? "" : this.generatorType.getKey(), var1);
        int var2 = this.gameMode.getId();
        if (this.hardcore) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.dimension);
        var1.writeByte(this.difficulty);
        var1.writeByte(this.worldHeight);
        var1.writeByte(this.maxPlayerCount);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleLogin(this);
    }

    @Override
    public int getSize() {
        int var1 = 0;
        if (this.generatorType != null) {
            var1 = this.generatorType.getKey().length();
        }

        return 6 + 2 * var1 + 4 + 4 + 1 + 1 + 1;
    }
}

