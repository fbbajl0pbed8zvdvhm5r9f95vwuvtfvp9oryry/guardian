package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import org.slf4j.Logger;

public class MineTravellingBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SPAWN_TIME = 200;
    private long age = 0L;
    private ResourceKey<LevelStem> dimension = LevelStem.OVERWORLD;
    private boolean revisit;

    public MineTravellingBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.MINE_TRAVELLING_BLOCK_ENTITY, blockPos, blockState);
    }

    public long age() {
        return this.age;
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        compoundTag.putLong("age", this.age);
        compoundTag.putBoolean("revisit", this.revisit);
        compoundTag.store("dimension", ResourceKey.codec(Registries.LEVEL_STEM), this.dimension);
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        this.age = compoundTag.getLongOr("age", 0L);
        this.revisit = compoundTag.getBooleanOr("revisit", false);
        this.dimension = compoundTag.read("dimension", ResourceKey.codec(Registries.LEVEL_STEM)).orElse(LevelStem.OVERWORLD);
    }

    public void setDimension(ResourceKey<LevelStem> resourceKey) {
        this.dimension = resourceKey;
    }

    public void setRevisitBlock(boolean bl) {
        this.revisit = bl;
    }

    public static void gatewayAnimationTick(Level level, BlockPos blockPos, BlockState blockState, MineTravellingBlockEntity mineTravellingBlockEntity) {
        mineTravellingBlockEntity.age++;
    }

    public static void portalTick(Level level, BlockPos blockPos, BlockState blockState, MineTravellingBlockEntity mineTravellingBlockEntity) {
        boolean bl = mineTravellingBlockEntity.isSpawning();
        mineTravellingBlockEntity.age++;
        if (bl != mineTravellingBlockEntity.isSpawning()) {
            setChanged(level, blockPos, blockState);
        }
    }

    public boolean isSpawning() {
        return this.age < 200L;
    }

    public boolean shouldPeriodicallyBeam() {
        return (int)this.age / 200 % 6 == 0;
    }

    public float periodicallyBeam(float f) {
        float g = ((float)this.age + f) % 200.0F;
        return Mth.clamp(g / 200.0F, 0.0F, 1.0F);
    }

    public float getSpawnPercent(float f) {
        return Mth.clamp(((float)this.age + f) / 200.0F, 0.0F, 1.0F);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public boolean shouldRenderFace(Direction direction) {
        return Block.shouldRenderFace(this.getBlockState(), this.level.getBlockState(this.getBlockPos().relative(direction)), direction);
    }

    public int getParticleAmount() {
        int i = 0;

        for (Direction direction : Direction.values()) {
            i += this.shouldRenderFace(direction) ? 1 : 0;
        }

        return i;
    }

    public ResourceKey<Level> getTargetDimension() {
        return Registries.levelStemToLevel(this.dimension);
    }

    public boolean isRevisitBlock() {
        return this.revisit;
    }
}

