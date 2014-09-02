package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2638;
import net.minecraft.class_4541;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class SpawnerMinecartEntity extends AbstractMinecartEntity {
    private final SpawnerBlockEntityBehavior spawner = new class_4541(this);

    public SpawnerMinecartEntity(World var1) {
        super(var1);
    }

    public SpawnerMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public class_2638 method_11169() {
        return class_2638.SPAWNER;
    }

    @Override
    public BlockState getDefaultContainedBlock() {
        return Blocks.SPAWNER.getDefaultState();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.spawner.deserialize(var1);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        this.spawner.serialize(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        this.spawner.handleStatus(var1);
    }

    @Override
    public void tick() {
        super.tick();
        this.spawner.tick();
    }

    @Environment(EnvType.CLIENT)
    public SpawnerBlockEntityBehavior getSpawnerBehavior() {
        return this.spawner;
    }
}

