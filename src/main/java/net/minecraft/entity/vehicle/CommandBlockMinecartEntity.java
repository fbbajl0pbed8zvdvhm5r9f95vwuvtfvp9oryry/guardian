package net.minecraft.entity.vehicle;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CommandBlockMinecartEntity extends MinecartEntity {
    private static final int COMMAND = SyncedData.registerEntity(CommandBlockMinecartEntity.class);
    private static final int LAST_OUTPUT = SyncedData.registerEntity(CommandBlockMinecartEntity.class);
    private final CommandExecutor executor = new CommandExecutor() {
        @Override
        public void markDirty() {
            CommandBlockMinecartEntity.this.getSyncedData().update(CommandBlockMinecartEntity.COMMAND, this.getCommand());
            CommandBlockMinecartEntity.this.getSyncedData().update(CommandBlockMinecartEntity.LAST_OUTPUT, Text.Serializer.toJson(this.getLastOutput()));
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
        this.getSyncedData().register(COMMAND, "");
        this.getSyncedData().register(LAST_OUTPUT, "");
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.executor.readNbt(nbtCompound);
        this.getSyncedData().update(COMMAND, this.getCommandExecutor().getCommand());
        this.getSyncedData().update(LAST_OUTPUT, Text.Serializer.toJson(this.getCommandExecutor().getLastOutput()));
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
    public boolean interact(PlayerEntity playerEntity, ItemStack itemStack, InteractionHand interactionHand) {
        this.executor.openScreen(playerEntity);
        return false;
    }

    @Override
    public void onDataValueChanged(int i) {
        super.onDataValueChanged(i);
        if (i == LAST_OUTPUT) {
            try {
                this.executor.setLastOutput(Text.Serializer.fromJson(this.getSyncedData().getString(LAST_OUTPUT)));
            } catch (Throwable var3) {
            }
        } else if (i == COMMAND) {
            this.executor.setCommand(this.getSyncedData().getString(COMMAND));
        }
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }
}

