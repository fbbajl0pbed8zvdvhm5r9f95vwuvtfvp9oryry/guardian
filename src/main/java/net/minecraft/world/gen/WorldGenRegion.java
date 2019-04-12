package net.minecraft.world.gen;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldData;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.tick.DelegatedTickList;
import net.minecraft.world.tick.TickList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenRegion implements WorldAccess {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<ChunkAccess> cache;
    private final int chunkX;
    private final int chunkZ;
    private final int sizeZ;
    private final ServerWorld world;
    private final long seed;
    private final int seaLevel;
    private final WorldData data;
    private final Random random;
    private final Dimension dimension;
    private final BaseChunkGeneratorSettings generatorSettings;
    private final TickList<Block> blockTicks = new DelegatedTickList<>(blockPos -> this.m_13730734(blockPos).getBlockTicks());
    private final TickList<Fluid> fluidTicks = new DelegatedTickList<>(blockPos -> this.m_13730734(blockPos).getFluidTicks());

    public WorldGenRegion(ServerWorld serverWorld, List<ChunkAccess> list) {
        int i = MathHelper.floor(Math.sqrt(list.size()));
        if (i * i != list.size()) {
            throw new IllegalStateException("Cache size is not a square.");
        }

        ChunkPos chunkPos = list.get(list.size() / 2).getPos();
        this.cache = list;
        this.chunkX = chunkPos.x;
        this.chunkZ = chunkPos.z;
        this.sizeZ = i;
        this.world = serverWorld;
        this.seed = serverWorld.getSeed();
        this.generatorSettings = serverWorld.getChunkSource().getGenerator().m_85794930();
        this.seaLevel = serverWorld.getSeaLevel();
        this.data = serverWorld.getData();
        this.random = serverWorld.getRandom();
        this.dimension = serverWorld.getDimension();
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }

    @Override
    public ChunkAccess m_94964779(int i, int j) {
        return this.m_55663379(i, j, ChunkStatus.EMPTY);
    }

    @Nullable
    @Override
    public ChunkAccess m_62555072(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkAccess chunkAccess;
        if (this.isChunkLoaded(i, j)) {
            ChunkPos chunkPos = this.cache.get(0).getPos();
            int k = i - chunkPos.x;
            int l = j - chunkPos.z;
            chunkAccess = this.cache.get(k + l * this.sizeZ);
            if (chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                return chunkAccess;
            }
        } else {
            chunkAccess = null;
        }

        if (!bl) {
            return null;
        } else {
            ChunkAccess chunkAccess3 = this.cache.get(0);
            ChunkAccess chunkAccess4 = this.cache.get(this.cache.size() - 1);
            LOGGER.error("Requested chunk : {} {}", i, j);
            LOGGER.error("Region bounds : {} {} | {} {}", chunkAccess3.getPos().x, chunkAccess3.getPos().z, chunkAccess4.getPos().x, chunkAccess4.getPos().z);
            if (chunkAccess != null) {
                throw new RuntimeException(
                    String.format("Chunk is not of correct status. Expecting %s, got %s | %s %s", chunkStatus, chunkAccess.getStatus(), i, j)
                );
            } else {
                throw new RuntimeException(String.format("We are asking a region for a chunk out of bound | %s %s", i, j));
            }
        }
    }

    @Override
    public boolean isChunkLoaded(int i, int j) {
        ChunkAccess chunkAccess = this.cache.get(0);
        ChunkAccess chunkAccess2 = this.cache.get(this.cache.size() - 1);
        return i >= chunkAccess.getPos().x && i <= chunkAccess2.getPos().x && j >= chunkAccess.getPos().z && j <= chunkAccess2.getPos().z;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.m_94964779(blockPos.getX() >> 4, blockPos.getZ() >> 4).getBlockState(blockPos);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.m_13730734(blockPos).getFluidState(blockPos);
    }

    @Nullable
    @Override
    public PlayerEntity m_30458607(double d, double e, double f, double g, Predicate<Entity> predicate) {
        return null;
    }

    @Override
    public int getAmbientDarkness() {
        return 0;
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        Biome biome = this.m_13730734(blockPos).getBiomes()[blockPos.getX() & 15 | (blockPos.getZ() & 15) << 4];
        if (biome == null) {
            throw new RuntimeException(String.format("Biome is null @ %s", blockPos));
        } else {
            return biome;
        }
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.getChunkSource().m_42492483().m_29793286(lightType).m_01234367(blockPos);
    }

    @Override
    public int getLight(BlockPos blockPos, int i) {
        return this.m_13730734(blockPos).m_78488376(blockPos, i, this.getDimension().hasSkyLight());
    }

    @Override
    public boolean breakBlock(BlockPos blockPos, boolean bl) {
        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.isAir()) {
            return false;
        }

        if (bl) {
            BlockEntity blockEntity = blockState.getBlock().hasBlockEntity() ? this.getBlockEntity(blockPos) : null;
            Block.dropItems(blockState, this.world, blockPos, blockEntity);
        }

        return this.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        ChunkAccess chunkAccess = this.m_13730734(blockPos);
        BlockEntity blockEntity = chunkAccess.getBlockEntity(blockPos);
        if (blockEntity != null) {
            return blockEntity;
        }

        NbtCompound nbtCompound = chunkAccess.getPendingBlockEntity(blockPos);
        if (nbtCompound != null) {
            if ("DUMMY".equals(nbtCompound.getString("id"))) {
                Block block = this.getBlockState(blockPos).getBlock();
                if (!(block instanceof BlockEntityProvider)) {
                    return null;
                }

                blockEntity = ((BlockEntityProvider)block).createBlockEntity(this.world);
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
        ChunkAccess chunkAccess = this.m_13730734(blockPos);
        BlockState blockState2 = chunkAccess.setBlockState(blockPos, blockState, false);
        if (blockState2 != null) {
            this.world.m_75736867(blockPos, blockState2, blockState);
        }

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
        this.m_13730734(blockPos).markForPostProcessing(blockPos);
    }

    @Override
    public boolean addEntity(Entity entity) {
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        this.m_94964779(i, j).addEntity(entity);
        return true;
    }

    @Override
    public boolean removeBlock(BlockPos blockPos, boolean bl) {
        return this.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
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
    public int getDirectSignal(BlockPos blockPos, Direction direction) {
        return this.getBlockState(blockPos).getDirectSignal(this, blockPos, direction);
    }

    @Override
    public boolean isClient() {
        return false;
    }

    @Deprecated
    public ServerWorld getWorld() {
        return this.world;
    }

    @Override
    public WorldData getData() {
        return this.data;
    }

    @Override
    public LocalDifficulty getLocalDifficulty(BlockPos blockPos) {
        if (!this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            throw new RuntimeException("We are asking a region for a chunk out of bound");
        } else {
            return new LocalDifficulty(this.world.getDifficulty(), this.world.getTimeOfDay(), 0L, this.world.getMoonSize());
        }
    }

    @Override
    public ChunkSource getChunkSource() {
        return this.world.getChunkSource();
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
        return this.m_94964779(i >> 4, j >> 4).getHeight(type, i & 15, j & 15) + 1;
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
    }

    @Override
    public void m_92696259(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockPos getSpawnPoint() {
        return this.world.getSpawnPoint();
    }

    @Override
    public Dimension getDimension() {
        return this.dimension;
    }

    @Override
    public boolean m_75931367(BlockPos blockPos, Predicate<BlockState> predicate) {
        return predicate.test(this.getBlockState(blockPos));
    }

    @Override
    public <T extends Entity> List<T> m_07436051(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate) {
        return Collections.emptyList();
    }

    @Override
    public List<Entity> getEntities(@Nullable Entity entity, Box box, @Nullable Predicate<? super Entity> predicate) {
        return Collections.emptyList();
    }

    @Override
    public List<PlayerEntity> m_82008136() {
        return Collections.emptyList();
    }

    @Override
    public BlockPos getHeight(HeightMap.Type type, BlockPos blockPos) {
        return new BlockPos(blockPos.getX(), this.getHeight(type, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
    }
}

