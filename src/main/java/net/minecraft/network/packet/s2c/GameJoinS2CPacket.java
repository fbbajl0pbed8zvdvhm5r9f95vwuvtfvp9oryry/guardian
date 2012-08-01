package net.minecraft.network.packet.s2c;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelGeneratorType;

public class GameJoinS2CPacket extends Packet {
    public int entityId = 0;
    public LevelGeneratorType levelType;
    public boolean hardcore;
    public GameMode gameMode;
    public int dimension;
    public byte difficulty;
    public byte worldHeight;
    public byte maxPlayers;

    public GameJoinS2CPacket() {
    }

    public GameJoinS2CPacket(int var1, LevelGeneratorType var2, GameMode var3, boolean var4, int var5, int var6, int var7, int var8) {
        this.entityId = var1;
        this.levelType = var2;
        this.dimension = var5;
        this.difficulty = (byte)var6;
        this.gameMode = var3;
        this.worldHeight = (byte)var7;
        this.maxPlayers = (byte)var8;
        this.hardcore = var4;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.entityId = var1.readInt();
        String var2 = getString(var1, 16);
        this.levelType = LevelGeneratorType.getTypeFromName(var2);
        if (this.levelType == null) {
            this.levelType = LevelGeneratorType.DEFAULT;
        }

        int var3 = var1.readByte();
        this.hardcore = (var3 & 8) == 8;
        var3 &= -9;
        this.gameMode = GameMode.setGameModeWithId(var3);
        this.dimension = var1.readByte();
        this.difficulty = var1.readByte();
        this.worldHeight = var1.readByte();
        this.maxPlayers = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.entityId);
        putString(this.levelType == null ? "" : this.levelType.getName(), var1);
        int var2 = this.gameMode.getGameModeId();
        if (this.hardcore) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.dimension);
        var1.writeByte(this.difficulty);
        var1.writeByte(this.worldHeight);
        var1.writeByte(this.maxPlayers);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onGameJoin(this);
    }

    @Override
    public int getSize() {
        int var1 = 0;
        if (this.levelType != null) {
            var1 = this.levelType.getName().length();
        }

        return 6 + 2 * var1 + 4 + 4 + 1 + 1 + 1;
    }
}

