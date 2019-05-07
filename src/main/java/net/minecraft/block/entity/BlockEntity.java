package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private final BlockEntityType<?> type;
    @Nullable
    protected World world;
    protected BlockPos pos = BlockPos.ORIGIN;
    protected boolean removed;
    @Nullable
    private BlockState blockState;
    private boolean f_98752809;

    public BlockEntity(BlockEntityType<?> blockEntityType) {
        this.type = blockEntityType;
    }

    @Nullable
    public World getWorld() {
        return this.world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public boolean hasWorld() {
        return this.world != null;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.pos = new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z"));
    }

    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        return this.writeMetadata(nbtCompound);
    }

    private NbtCompound writeMetadata(NbtCompound nbtCompound) {
        Identifier identifier = BlockEntityType.getKey(this.getType());
        if (identifier == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        nbtCompound.putString("id", identifier.toString());
        nbtCompound.putInt("x", this.pos.getX());
        nbtCompound.putInt("y", this.pos.getY());
        nbtCompound.putInt("z", this.pos.getZ());
        return nbtCompound;
    }

    @Nullable
    public static BlockEntity fromNbt(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        return Registry.BLOCK_ENTITY_TYPE.m_45772998(new Identifier(string)).map(blockEntityType -> {
            try {
                return blockEntityType.create();
            } catch (Throwable throwable) {
                LOGGER.error("Failed to create block entity {}", string, throwable);
                return null;
            }
        }).map(blockEntity -> {
            try {
                blockEntity.readNbt(nbtCompound);
                return (BlockEntity)blockEntity;
            } catch (Throwable throwable) {
                LOGGER.error("Failed to load data for block entity {}", string, throwable);
                return null;
            }
        }).orElseGet(() -> {
            LOGGER.warn("Skipping BlockEntity with id {}", string);
            return null;
        });
    }

    public void markDirty() {
        if (this.world != null) {
            this.blockState = this.world.getBlockState(this.pos);
            this.world.notifyBlockEntityChanged(this.pos, this);
            if (!this.blockState.isAir()) {
                this.world.updateNeighborComparators(this.pos, this.blockState.getBlock());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double squaredDistanceTo(double d, double e, double f) {
        double g = this.pos.getX() + 0.5 - d;
        double h = this.pos.getY() + 0.5 - e;
        double i = this.pos.getZ() + 0.5 - f;
        return g * g + h * h + i * i;
    }

    @Environment(EnvType.CLIENT)
    public double getSquaredViewDistance() {
        return 4096.0;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public BlockState getBlockState() {
        if (this.blockState == null) {
            this.blockState = this.world.getBlockState(this.pos);
        }

        return this.blockState;
    }

    @Nullable
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return null;
    }

    public NbtCompound toNbt() {
        return this.writeMetadata(new NbtCompound());
    }

    public boolean isRemoved() {
        return this.removed;
    }

    public void markRemoved() {
        this.removed = true;
    }

    public void cancelRemoval() {
        this.removed = false;
    }

    public boolean doEvent(int i, int j) {
        return false;
    }

    public void clearBlockCache() {
        this.blockState = null;
    }

    public void populateCrashReport(CrashReportCategory crashReportCategory) {
        crashReportCategory.add("Name", () -> Registry.BLOCK_ENTITY_TYPE.getKey(this.getType()) + " // " + this.getClass().getCanonicalName());
        if (this.world != null) {
            CrashReportCategory.addBlockDetails(crashReportCategory, this.pos, this.getBlockState());
            CrashReportCategory.addBlockDetails(crashReportCategory, this.pos, this.world.getBlockState(this.pos));
        }
    }

    public void setPos(BlockPos blockPos) {
        this.pos = blockPos.immutable();
    }

    public boolean requireOpForPlacingWithNbt() {
        return false;
    }

    public void rotate(BlockRotation blockRotation) {
    }

    public void mirror(BlockMirror blockMirror) {
    }

    public BlockEntityType<?> getType() {
        return this.type;
    }

    public void m_32309779() {
        if (!this.f_98752809) {
            this.f_98752809 = true;
            LOGGER.warn("Block entity invalid: {} @ {}", () -> Registry.BLOCK_ENTITY_TYPE.getKey(this.getType()), this::getPos);
        }
    }
}

