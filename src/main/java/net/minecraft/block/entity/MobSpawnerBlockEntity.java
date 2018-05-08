package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.spawner.MobSpawnerEntry;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MobSpawnerBlockEntity extends BlockEntity implements Tickable {
    private final MobSpawner spawner = new MobSpawner() {
        @Override
        public void broacastEvent(int i) {
            MobSpawnerBlockEntity.this.world.addBlockEvent(MobSpawnerBlockEntity.this.pos, Blocks.MOB_SPAWNER, i, 0);
        }

        @Override
        public World getWorld() {
            return MobSpawnerBlockEntity.this.world;
        }

        @Override
        public BlockPos getPos() {
            return MobSpawnerBlockEntity.this.pos;
        }

        @Override
        public void setSpawnEntry(MobSpawnerEntry mobSpawnerEntry) {
            super.setSpawnEntry(mobSpawnerEntry);
            if (this.getWorld() != null) {
                BlockState blockState = this.getWorld().getBlockState(this.getPos());
                this.getWorld().notifyBlockChanged(MobSpawnerBlockEntity.this.pos, blockState, blockState, 4);
            }
        }
    };

    public MobSpawnerBlockEntity() {
        super(BlockEntityType.MOB_SPAWNER);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.spawner.readNbt(nbtCompound);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.spawner.writeNbt(nbtCompound);
        return nbtCompound;
    }

    @Override
    public void tick() {
        this.spawner.tick();
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 1, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        NbtCompound nbtCompound = this.writeNbt(new NbtCompound());
        nbtCompound.remove("SpawnPotentials");
        return nbtCompound;
    }

    @Override
    public boolean doEvent(int i, int j) {
        return this.spawner.doEvent(i) ? true : super.doEvent(i, j);
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }

    public MobSpawner getSpawner() {
        return this.spawner;
    }
}

