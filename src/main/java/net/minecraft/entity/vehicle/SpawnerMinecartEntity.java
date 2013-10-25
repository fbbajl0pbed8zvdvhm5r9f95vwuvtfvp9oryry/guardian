package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.block.entity.class_1579;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class SpawnerMinecartEntity extends AbstractMinecartEntity {
    private final SpawnerBlockEntityBehavior spawner = new class_1579(this);

    public SpawnerMinecartEntity(World var1) {
        super(var1);
    }

    public SpawnerMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public int method_5417() {
        return 4;
    }

    @Override
    public Block method_5421() {
        return Blocks.SPAWNER;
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

