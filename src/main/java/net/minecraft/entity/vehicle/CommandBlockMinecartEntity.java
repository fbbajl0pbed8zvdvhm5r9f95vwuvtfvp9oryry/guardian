package net.minecraft.entity.vehicle;

import net.minecraft.class_1983;
import net.minecraft.class_2638;
import net.minecraft.class_4540;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

public class CommandBlockMinecartEntity extends AbstractMinecartEntity {
    private final CommandBlockExecutor executor = new class_4540(this);
    private int lastExecuted = 0;

    public CommandBlockMinecartEntity(World var1) {
        super(var1);
    }

    public CommandBlockMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.getDataTracker().track(23, "");
        this.getDataTracker().track(24, "");
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.executor.fromNbt(var1);
        this.getDataTracker().setProperty(23, this.getCommandExecutor().getCommand());
        this.getDataTracker().setProperty(24, class_1983.method_7476(this.getCommandExecutor().getLastOutput()));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        this.executor.toNbt(var1);
    }

    @Override
    public class_2638 method_11169() {
        return class_2638.COMMAND_BLOCK;
    }

    @Override
    public BlockState getDefaultContainedBlock() {
        return Blocks.COMMAND_BLOCK.getDefaultState();
    }

    public CommandBlockExecutor getCommandExecutor() {
        return this.executor;
    }

    @Override
    public void onActivatorRail(int var1, int var2, int var3, boolean var4) {
        if (var4 && this.ticksAlive - this.lastExecuted >= 4) {
            this.getCommandExecutor().execute(this.world);
            this.lastExecuted = this.ticksAlive;
        }
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        this.executor.interact(var1);
        return false;
    }

    @Override
    public void method_8364(int var1) {
        super.method_8364(var1);
        if (var1 == 24) {
            try {
                this.executor.setLastOutput(class_1983.method_7479(this.getDataTracker().getString(24)));
            } catch (Throwable var3) {
            }
        } else if (var1 == 23) {
            this.executor.setCommand(this.getDataTracker().getString(23));
        }
    }
}

