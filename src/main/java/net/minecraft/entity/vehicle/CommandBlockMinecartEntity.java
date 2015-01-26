package net.minecraft.entity.vehicle;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandBlockMinecartEntity extends MinecartEntity {
    private final CommandExecutor executor = new CommandExecutor() {
        @Override
        public void markDirty() {
            CommandBlockMinecartEntity.this.getSyncedData().update(23, this.getCommand());
            CommandBlockMinecartEntity.this.getSyncedData().update(24, Text.Serializer.toJson(this.getLastOutput()));
        }

        @Environment(EnvType.CLIENT)
        @Override
        public int getType() {
            return 1;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public void writeInfo(ByteBuf byteBuf) {
            byteBuf.writeInt(CommandBlockMinecartEntity.this.getNetworkId());
        }

        @Override
        public BlockPos getCommandSourceBlockPos() {
            return new BlockPos(CommandBlockMinecartEntity.this.x, CommandBlockMinecartEntity.this.y + 0.5, CommandBlockMinecartEntity.this.z);
        }

        @Override
        public Vec3d getCommandSourcePos() {
            return new Vec3d(CommandBlockMinecartEntity.this.x, CommandBlockMinecartEntity.this.y, CommandBlockMinecartEntity.this.z);
        }

        @Override
        public World getCommandSourceWorld() {
            return CommandBlockMinecartEntity.this.world;
        }

        @Override
        public Entity asEntity() {
            return CommandBlockMinecartEntity.this;
        }
    };
    private int lastExecuted = 0;

    public CommandBlockMinecartEntity(World world) {
        super(world);
    }

    public CommandBlockMinecartEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(23, "");
        this.getSyncedData().register(24, "");
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.executor.readNbt(nbtCompound);
        this.getSyncedData().update(23, this.getCommandExecutor().getCommand());
        this.getSyncedData().update(24, Text.Serializer.toJson(this.getCommandExecutor().getLastOutput()));
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        this.executor.writeNbt(nbtCompound);
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.COMMAND_BLOCK;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.COMMAND_BLOCK.defaultState();
    }

    public CommandExecutor getCommandExecutor() {
        return this.executor;
    }

    @Override
    public void onActivatorRail(int i, int j, int k, boolean bl) {
        if (bl && this.ticks - this.lastExecuted >= 4) {
            this.getCommandExecutor().run(this.world);
            this.lastExecuted = this.ticks;
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity) {
        this.executor.openScreen(playerEntity);
        return false;
    }

    @Override
    public void onDataValueChanged(int i) {
        super.onDataValueChanged(i);
        if (i == 24) {
            try {
                this.executor.setLastOutput(Text.Serializer.fromJson(this.getSyncedData().getString(24)));
            } catch (Throwable var3) {
            }
        } else if (i == 23) {
            this.executor.setCommand(this.getSyncedData().getString(23));
        }
    }
}

