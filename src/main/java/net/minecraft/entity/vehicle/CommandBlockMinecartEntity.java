package net.minecraft.entity.vehicle;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.Text__Serializer;
import net.minecraft.world.World;

public class CommandBlockMinecartEntity extends MinecartEntity {
    private final CommandExecutor executor = new CommandBlockMinecartEntity__99305685(this);
    private int lastExecuted = 0;

    public CommandBlockMinecartEntity(World var1) {
        super(var1);
    }

    public CommandBlockMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(23, "");
        this.getSyncedData().register(24, "");
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.executor.readNbt(var1);
        this.getSyncedData().update(23, this.getCommandExecutor().getCommand());
        this.getSyncedData().update(24, Text__Serializer.toJson(this.getCommandExecutor().getLastOutput()));
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        this.executor.writeNbt(var1);
    }

    @Override
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.COMMAND_BLOCK;
    }

    @Override
    public Block getDefaultDisplayBlock() {
        return Blocks.COMMAND_BLOCK;
    }

    public CommandExecutor getCommandExecutor() {
        return this.executor;
    }

    @Override
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        if (var4 && this.ticks - this.lastExecuted >= 4) {
            this.getCommandExecutor().run(this.world);
            this.lastExecuted = this.ticks;
        }
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (this.world.isClient) {
            var1.openCommandBlockMenu(this.getCommandExecutor());
        }

        return super.interact(var1);
    }

    @Override
    public void onDataValueChanged(int var1) {
        super.onDataValueChanged(var1);
        if (var1 == 24) {
            try {
                this.executor.setLastOutput(Text__Serializer.fromJson(this.getSyncedData().getString(24)));
            } catch (Throwable var3) {
            }
        } else if (var1 == 23) {
            this.executor.setCommand(this.getSyncedData().getString(23));
        }
    }
}

