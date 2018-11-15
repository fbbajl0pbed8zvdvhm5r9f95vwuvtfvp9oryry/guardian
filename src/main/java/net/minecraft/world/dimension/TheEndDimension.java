package net.minecraft.world.dimension;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.dimension.end.DragonFight;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.chunk.settings.TheEndGeneratorSettings;

public class TheEndDimension extends Dimension {
    public static final BlockPos SPAWN_POINT = new BlockPos(100, 50, 0);
    private final DragonFight dragonFight;

    public TheEndDimension(World world, DimensionType dimensionType) {
        super(world, dimensionType);
        NbtCompound nbtCompound = world.getData().getDimensionData(DimensionType.THE_END);
        this.dragonFight = world instanceof ServerWorld ? new DragonFight((ServerWorld)world, nbtCompound.getCompound("DragonFight")) : null;
    }

    @Override
    public AbstractChunkGenerator<?> createChunkGenerator() {
        TheEndGeneratorSettings theEndGeneratorSettings = ChunkGeneratorType.FLOATING_ISLANDS.createSettings();
        theEndGeneratorSettings.setDefaultBlock(Blocks.END_STONE.defaultState());
        theEndGeneratorSettings.setDefaultFluid(Blocks.AIR.defaultState());
        theEndGeneratorSettings.setSpawnPoint(this.getForcedSpawnPoint());
        return ChunkGeneratorType.FLOATING_ISLANDS
            .create(this.world, BiomeSourceType.THE_END.create(BiomeSourceType.THE_END.createSettings().setSeed(this.world.getSeed())), theEndGeneratorSettings);
    }

    @Override
    public float getTimeOfDay(long l, float f) {
        return 0.0F;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    @Override
    public float[] getSunriseColor(float f, float g) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float f, float g) {
        int i = 10518688;
        float h = MathHelper.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        float j = 0.627451F;
        float k = 0.5019608F;
        float l = 0.627451F;
        j *= h * 0.0F + 0.15F;
        k *= h * 0.0F + 0.15F;
        l *= h * 0.0F + 0.15F;
        return new Vec3d(j, k, l);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasGround() {
        return false;
    }

    @Override
    public boolean hasSpawnPoint() {
        return false;
    }

    @Override
    public boolean isNatural() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getCloudHeight() {
        return 8.0F;
    }

    @Nullable
    @Override
    public BlockPos findValidSpawnPoint(ChunkPos chunkPos, boolean bl) {
        Random random = new Random(this.world.getSeed());
        BlockPos blockPos = new BlockPos(chunkPos.getMinBlockPosX() + random.nextInt(15), 0, chunkPos.getMaxBlockPosZ() + random.nextInt(15));
        return this.world.getTopBlockState(blockPos).getMaterial().blocksMovement() ? blockPos : null;
    }

    @Override
    public BlockPos getForcedSpawnPoint() {
        return SPAWN_POINT;
    }

    @Nullable
    @Override
    public BlockPos findValidSpawnPos(int i, int j, boolean bl) {
        return this.findValidSpawnPoint(new ChunkPos(i >> 4, j >> 4), bl);
    }

    @Override
    public DimensionType getType() {
        return DimensionType.THE_END;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFogThick(int i, int j) {
        return false;
    }

    @Override
    public void saveData() {
        NbtCompound nbtCompound = new NbtCompound();
        if (this.dragonFight != null) {
            nbtCompound.put("DragonFight", this.dragonFight.toNbt());
        }

        this.world.getData().setDimensionData(DimensionType.THE_END, nbtCompound);
    }

    @Override
    public void tick() {
        if (this.dragonFight != null) {
            this.dragonFight.tick();
        }
    }

    @Nullable
    public DragonFight getDragonFight() {
        return this.dragonFight;
    }
}

