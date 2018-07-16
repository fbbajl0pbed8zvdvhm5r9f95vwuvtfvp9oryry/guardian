package net.minecraft.world.gen;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldData;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.tick.DelegatedTickList;
import net.minecraft.world.tick.TickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenRegion implements WorldAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ProtoChunk[] cache;
    private final int chunkX;
    private final int chunkZ;
    private final int sizeX;
    private final int sizeZ;
    private final World world;
    private final long seed;
    private final int seaLevel;
    private final WorldData data;
    private final Random random;
    private final Dimension dimension;
    private final ChunkGeneratorSettings generatorSettings;
    private final TickList<Block> blockTicks = new DelegatedTickList<>(blockPos -> this.getChunk(blockPos).getBlockTicks());
    private final TickList<Fluid> fluidTicks = new DelegatedTickList<>(blockPos -> this.getChunk(blockPos).getFluidTicks());

    public WorldGenRegion(ProtoChunk[] protoChunks, int i, int j, int k, int l, World world) {
        this.cache = protoChunks;
        this.chunkX = k;
        this.chunkZ = l;
        this.sizeX = i;
        this.sizeZ = j;
        this.world = world;
        this.seed = world.getSeed();
        this.generatorSettings = world.getChunkSource().getGenerator().getSettings();
        this.seaLevel = world.getSeaLevel();
        this.data = world.getData();
        this.random = world.getRandom();
        this.dimension = world.getDimension();
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }

    public boolean hasChunkAt(int i, int j) {
        ChunkAccess chunkAccess = this.cache[0];
        ChunkAccess chunkAccess2 = this.cache[this.cache.length - 1];
        return i >= chunkAccess.getPos().x && i <= chunkAccess2.getPos().x && j >= chunkAccess.getPos().z && j <= chunkAccess2.getPos().z;
    }

    @Override
    public ChunkAccess getChunkAt(int i, int j) {
        if (this.hasChunkAt(i, j)) {
            int k = i - this.cache[0].getPos().x;
            int l = j - this.cache[0].getPos().z;
            return this.cache[k + l * this.sizeX];
        } else {
            ChunkAccess chunkAccess = this.cache[0];
            ChunkAccess chunkAccess2 = this.cache[this.cache.length - 1];
            LOGGER.error("Requested chunk : {} {}", i, j);
            LOGGER.error("Region bounds : {} {} | {} {}", chunkAccess.getPos().x, chunkAccess.getPos().z, chunkAccess2.getPos().x, chunkAccess2.getPos().z);
            throw new RuntimeException(String.format("We are asking a region for a chunk out of bound | %s %s", i, j));
        }
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.getChunk(blockPos).getBlockState(blockPos);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.getChunk(blockPos).getFluidState(blockPos);
    }

    @Nullable
    @Override
    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, Predicate<Entity> predicate) {
        return null;
    }

    @Override
    public int getAmbientDarkness() {
        return 0;
    }

    @Override
    public boolean isAir(BlockPos blockPos) {
        return this.getBlockState(blockPos).isAir();
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        Biome biome = this.getChunk(blockPos).getBiomes()[blockPos.getX() & 15 | (blockPos.getZ() & 15) << 4];
        if (biome == null) {
            throw new RuntimeException(String.format("Biome is null @ %s", blockPos));
        } else {
            return biome;
        }
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        ChunkAccess chunkAccess = this.getChunk(blockPos);
        return chunkAccess.getLight(lightType, blockPos, this.getDimension().hasSkyLight());
    }

    @Override
    public int getLight(BlockPos blockPos, int i) {
        return this.getChunk(blockPos).getLight(blockPos, i, this.getDimension().hasSkyLight());
    }

    @Override
    public boolean isChunkLoaded(int i, int j, boolean bl) {
        return this.hasChunkAt(i, j);
    }

    @Override
    public boolean breakBlock(BlockPos blockPos, boolean bl) {
        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.isAir()) {
            return false;
        }

        if (bl) {
            blockState.dropItems(this.world, blockPos, 0);
        }

        return this.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return this.getChunk(blockPos).hasSkyAccess(blockPos);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.getChunk(blockPos);
        BlockEntity blockEntity = chunkAccess.getBlockEntity(blockPos);
        if (blockEntity != null) {
            return blockEntity;
        }

        NbtCompound nbtCompound = chunkAccess.getPendingBlockEntity(blockPos);
        if (nbtCompound != null) {
            if ("DUMMY".equals(nbtCompound.getString("id"))) {
                blockEntity = ((BlockEntityProvider)this.getBlockState(blockPos).getBlock()).createBlockEntity(this.world);
            } else {
                blockEntity = BlockEntity.fromNbt(nbtCompound);
            }

            if (blockEntity != null) {
                chunkAccess.setBlockEntity(blockPos, blockEntity);
                return blockEntity;
            }
        }

        if (chunkAccess.getBlockState(blockPos).getBlock() instanceof BlockEntityProvider) {
            LOGGER.warn("Tried to access a block entity before it was created. {}", blockPos);
        }

        return null;
    }

    @Override
    public boolean setBlockState(BlockPos blockPos, BlockState blockState, int i) {
        ChunkAccess chunkAccess = this.getChunk(blockPos);
        BlockState blockState2 = chunkAccess.setBlockState(blockPos, blockState, false);
        Block block = blockState.getBlock();
        if (block.hasBlockEntity()) {
            if (chunkAccess.getStatus().getChunkType() == ChunkStatus.ChunkType.WORLD_CHUNK) {
                chunkAccess.setBlockEntity(blockPos, ((BlockEntityProvider)block).createBlockEntity(this));
            } else {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putInt("x", blockPos.getX());
                nbtCompound.putInt("y", blockPos.getY());
                nbtCompound.putInt("z", blockPos.getZ());
                nbtCompound.putString("id", "DUMMY");
                chunkAccess.loadBlockEntity(nbtCompound);
            }
        } else if (blockState2 != null && blockState2.getBlock().hasBlockEntity()) {
            chunkAccess.removeBlockEntity(blockPos);
        }

        if (blockState.needsPostProcessing(this, blockPos)) {
            this.markForPostProcessing(blockPos);
        }

        return true;
    }

    private void markForPostProcessing(BlockPos blockPos) {
        this.getChunk(blockPos).markForPostProcessing(blockPos);
    }

    @Override
    public boolean addEntity(Entity entity) {
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        this.getChunkAt(i, j).addEntity(entity);
        return true;
    }

    @Override
    public boolean removeBlock(BlockPos blockPos) {
        return this.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
    }

    @Override
    public void setLight(LightType lightType, BlockPos blockPos, int i) {
        this.getChunk(blockPos).setLight(lightType, this.dimension.hasSkyLight(), blockPos, i);
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.world.getWorldBorder();
    }

    @Override
    public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return true;
    }

    @Override
    public VoxelShape m_19803363(@Nullable Entity entity, VoxelShape voxelShape, boolean bl, Set<Entity> set) {
        return VoxelShapes.empty();
    }

    @Override
    public List<Entity> getEntities(@Nullable Entity entity, Box box) {
        LOGGER.warn("Trying to get a list of entities during worldgen. Entities are not instanciated during worldgen, ignoring.");
        return Collections.emptyList();
    }

    @Override
    public int getDirectSignal(BlockPos blockPos, Direction direction) {
        return this.getBlockState(blockPos).getDirectSignal(this, blockPos, direction);
    }

    @Override
    public boolean isClient() {
        return false;
    }

    @Deprecated
    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public WorldData getData() {
        return this.data;
    }

    @Override
    public LocalDifficulty getLocalDifficulty(BlockPos blockPos) {
        if (!this.hasChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            throw new RuntimeException("We are asking a region for a chunk out of bound");
        } else {
            return new LocalDifficulty(this.world.getDifficulty(), this.world.getTimeOfDay(), 0L, this.world.getMoonSize());
        }
    }

    @Nullable
    @Override
    public <T extends SavedData> T loadSavedData(Function<String, T> function, String string) {
        return this.world.loadSavedData(function, string);
    }

    @Nullable
    @Override
    public SavedDataStorage getSavedDataStorage() {
        return this.world.getSavedDataStorage();
    }

    @Override
    public void setSavedData(String string, SavedData savedData) {
        this.world.setSavedData(string, savedData);
    }

    @Override
    public ChunkSource getChunkSource() {
        return this.world.getChunkSource();
    }

    @Override
    public WorldStorage getStorage() {
        return this.world.getStorage();
    }

    @Override
    public long getSeed() {
        return this.seed;
    }

    @Override
    public TickList<Block> getBlockTicks() {
        return this.blockTicks;
    }

    @Override
    public TickList<Fluid> getFluidTicks() {
        return this.fluidTicks;
    }

    @Override
    public int getSeaLevel() {
        return this.seaLevel;
    }

    @Override
    public Random getRandom() {
        return this.random;
    }

    @Override
    public void onBlockChanged(BlockPos blockPos, Block block) {
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        return this.getChunkAt(i >> 4, j >> 4).getHeight(type, i & 15, j & 15) + 1;
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
    }

    @Override
    public BlockPos getSpawnPoint() {
        return this.world.getSpawnPoint();
    }

    @Override
    public Dimension getDimension() {
        return this.dimension;
    }
}

