package net.minecraft.world.level.dimension.end;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeSourceType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorType;
import net.minecraft.world.level.dimension.Dimension;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.TheEndGeneratorSettings;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;

public class TheEndDimension extends Dimension {
    public static final BlockPos END_SPAWN_POINT = new BlockPos(100, 50, 0);
    private final EndDragonFight dragonFight;

    public TheEndDimension(Level level, DimensionType dimensionType) {
        super(level, dimensionType, 0.0F);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            LevelData levelData = serverLevel.getLevelData();
            if (levelData instanceof ServerLevelData) {
                CompoundTag compoundTag = ((ServerLevelData)levelData).getDimensionData();
                this.dragonFight = new EndDragonFight(serverLevel, compoundTag.getCompound("DragonFight"));
            } else {
                this.dragonFight = null;
            }
        } else {
            this.dragonFight = null;
        }

    }

    public ChunkGenerator<?> createRandomLevelGenerator() {
        TheEndGeneratorSettings theEndGeneratorSettings = (TheEndGeneratorSettings)ChunkGeneratorType.FLOATING_ISLANDS.createSettings();
        theEndGeneratorSettings.setDefaultBlock(Blocks.END_STONE.defaultBlockState());
        theEndGeneratorSettings.setDefaultFluid(Blocks.AIR.defaultBlockState());
        theEndGeneratorSettings.setSpawnPosition(this.getDimensionSpecificSpawn());
        return ChunkGeneratorType.FLOATING_ISLANDS.create(this.level, BiomeSourceType.THE_END.create(BiomeSourceType.THE_END.createSettings(this.level.getSeed())), theEndGeneratorSettings);
    }

    public float getTimeOfDay(long l, float f) {
        return 0.0F;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public float[] getSunriseColor(float f, float g) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public Vec3 getBrightnessDependentFogColor(Vec3 vec3, float f) {
        return vec3.scale(0.15000000596046448);
    }

    @Environment(EnvType.CLIENT)
    public boolean hasGround() {
        return false;
    }

    public boolean mayRespawn() {
        return false;
    }

    public boolean isNaturalDimension() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public float getCloudHeight() {
        return 8.0F;
    }

    @Nullable
    public BlockPos getSpawnPosInChunk(ChunkPos chunkPos, boolean bl) {
        Random random = new Random(this.level.getSeed());
        BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX() + random.nextInt(15), 0, chunkPos.getMaxBlockZ() + random.nextInt(15));
        return this.level.getTopBlockState(blockPos).getMaterial().blocksMotion() ? blockPos : null;
    }

    public BlockPos getDimensionSpecificSpawn() {
        return END_SPAWN_POINT;
    }

    @Nullable
    public BlockPos getValidSpawnPosition(int i, int j, boolean bl) {
        return this.getSpawnPosInChunk(new ChunkPos(i >> 4, j >> 4), bl);
    }

    public DimensionType getType() {
        return DimensionType.THE_END;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFoggyAt(int i, int j) {
        return false;
    }

    public void saveData(ServerLevelData serverLevelData) {
        CompoundTag compoundTag = new CompoundTag();
        if (this.dragonFight != null) {
            compoundTag.put("DragonFight", this.dragonFight.saveData());
        }

        serverLevelData.setDimensionData(compoundTag);
    }

    public void tick() {
        if (this.dragonFight != null) {
            this.dragonFight.tick();
        }

    }

    @Nullable
    public EndDragonFight getDragonFight() {
        return this.dragonFight;
    }
}

