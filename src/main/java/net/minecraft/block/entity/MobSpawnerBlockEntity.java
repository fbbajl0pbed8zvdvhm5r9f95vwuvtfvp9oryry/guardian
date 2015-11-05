package net.minecraft.block.entity;

import net.minecraft.block.Blocks;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.spawner.MobSpawnerEntry;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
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

    @Override
    public void readNbt(MinecraftServer minecraftServer, NbtCompound nbtCompound) {
        super.readNbt(minecraftServer, nbtCompound);
        this.spawner.readNbt(nbtCompound);
    }

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        this.spawner.writeNbt(nbtCompound);
    }

    @Override
    public void tick() {
        this.spawner.tick();
    }

    @Override
    public Packet<?> createUpdatePacket() {
        NbtCompound nbtCompound = new NbtCompound();
        this.writeNbt(nbtCompound);
        nbtCompound.remove("SpawnPotentials");
        return new BlockEntityUpdateS2CPacket(this.pos, 1, nbtCompound);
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

