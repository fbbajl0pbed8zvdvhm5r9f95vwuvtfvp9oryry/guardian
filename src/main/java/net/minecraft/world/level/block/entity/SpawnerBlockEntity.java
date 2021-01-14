package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnerBlockEntity extends BlockEntity implements TickableBlockEntity {
    private final BaseSpawner spawner = new BaseSpawner() {
        @Override
        public void broadcastEvent(int id) {
            SpawnerBlockEntity.this.level.blockEvent(SpawnerBlockEntity.this.worldPosition, Blocks.SPAWNER, id, 0);
        }

        @Override
        public Level getLevel() {
            return SpawnerBlockEntity.this.level;
        }

        @Override
        public BlockPos getPos() {
            return SpawnerBlockEntity.this.worldPosition;
        }

        @Override
        public void setNextSpawnData(SpawnData spawnData) {
            super.setNextSpawnData(spawnData);
            if (this.getLevel() != null) {
                BlockState blockState = this.getLevel().getBlockState(this.getPos());
                this.getLevel().sendBlockUpdated(SpawnerBlockEntity.this.worldPosition, blockState, blockState, 4);
            }
        }
    };

    public SpawnerBlockEntity() {
        super(BlockEntityType.MOB_SPAWNER);
    }

    @Override
    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        this.spawner.load(compoundTag);
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        this.spawner.save(compound);
        return compound;
    }

    @Override
    public void tick() {
        this.spawner.tick();
    }

    /**
     * Retrieves packet to send to the client whenever this Tile Entity is resynced via World.notifyBlockUpdate. For modded TE's, this packet comes back to you clientside in {@link #onDataPacket}
     */
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 1, this.getUpdateTag());
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag compoundTag = this.save(new CompoundTag());
        compoundTag.remove("SpawnPotentials");
        return compoundTag;
    }

    /**
     * See {@link Block#eventReceived} for more information. This must return true serverside before it is called clientside.
     */
    @Override
    public boolean triggerEvent(int id, int type) {
        return this.spawner.onEventTriggered(id) ? true : super.triggerEvent(id, type);
    }

    /**
     * Checks if players can use this tile entity to access operator (permission level 2) commands either directly or indirectly, such as give or setblock. A similar method exists for entities at {@link net.minecraft.entity.Entity#ignoreItemEntityData()}.<p>For example, {@link net.minecraft.tileentity.TileEntitySign#onlyOpsCanSetNbt() signs} (player right-clicking) and {@link net.minecraft.tileentity.TileEntityCommandBlock#onlyOpsCanSetNbt() command blocks} are considered accessible.</p>@return true if this block entity offers ways for unauthorized players to use restricted commands
     */
    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    public BaseSpawner getSpawner() {
        return this.spawner;
    }
}

