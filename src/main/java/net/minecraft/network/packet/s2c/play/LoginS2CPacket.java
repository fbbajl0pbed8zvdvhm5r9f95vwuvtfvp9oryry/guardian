package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class LoginS2CPacket extends Packet {
    public int gameVersion;
    public WorldGeneratorType generatorType;
    public boolean hardcore;
    public WorldSettings__GameMode gameMode;
    public int dimension;
    public Difficulty difficulty;
    public byte worldHeight;
    public byte maxPlayerCount;

    public LoginS2CPacket() {
    }

    public LoginS2CPacket(int var1, WorldGeneratorType var2, WorldSettings__GameMode var3, boolean var4, int var5, Difficulty var6, int var7, int var8) {
        this.gameVersion = var1;
        this.generatorType = var2;
        this.dimension = var5;
        this.difficulty = var6;
        this.gameMode = var3;
        this.worldHeight = (byte)var7;
        this.maxPlayerCount = (byte)var8;
        this.hardcore = var4;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.gameVersion = var1.readInt();
        String var2 = var1.readString(16);
        this.generatorType = WorldGeneratorType.byKey(var2);
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }

        int var3 = var1.readByte();
        this.hardcore = (var3 & 8) == 8;
        var3 &= -9;
        this.gameMode = WorldSettings__GameMode.byId(var3);
        this.dimension = var1.readByte();
        this.difficulty = Difficulty.byId(var1.readUnsignedByte());
        this.worldHeight = var1.readByte();
        this.maxPlayerCount = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.gameVersion);
        var1.writeString(this.generatorType == null ? "" : this.generatorType.getKey());
        int var2 = this.gameMode.getId();
        if (this.hardcore) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.dimension);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.worldHeight);
        var1.writeByte(this.maxPlayerCount);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleLogin(this);
    }

    @Override
    public String asString() {
        return String.format(
            "eid=%d, levelType='%s', gameType=%d, hardcore=%b, dimension=%d, difficulty=%s, height=%d, maxplayers=%d",
            this.gameVersion,
            this.generatorType == null ? "null" : this.generatorType.getKey(),
            this.gameMode.getId(),
            this.hardcore,
            this.dimension,
            this.difficulty,
            this.worldHeight,
            this.maxPlayerCount
        );
    }
}

