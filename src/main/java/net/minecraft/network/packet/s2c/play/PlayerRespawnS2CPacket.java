package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelGeneratorType;

public class PlayerRespawnS2CPacket implements Packet {
    private int dimensionId;
    private Difficulty difficulty;
    private GameMode field_8706;
    private LevelGeneratorType generatorType;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(int var1, Difficulty var2, LevelGeneratorType var3, GameMode var4) {
        this.dimensionId = var1;
        this.difficulty = var2;
        this.field_8706 = var4;
        this.generatorType = var3;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlayerRespawn(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.dimensionId = var1.readInt();
        this.difficulty = Difficulty.byOrdinal(var1.readUnsignedByte());
        this.field_8706 = GameMode.setGameModeWithId(var1.readUnsignedByte());
        this.generatorType = LevelGeneratorType.getTypeFromName(var1.readString(16));
        if (this.generatorType == null) {
            this.generatorType = LevelGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.dimensionId);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.field_8706.getGameModeId());
        var1.writeString(this.generatorType.getName());
    }

    @Environment(EnvType.CLIENT)
    public int getDimensionId() {
        return this.dimensionId;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    @Environment(EnvType.CLIENT)
    public GameMode method_7848() {
        return this.field_8706;
    }

    @Environment(EnvType.CLIENT)
    public LevelGeneratorType getGeneratorType() {
        return this.generatorType;
    }
}

