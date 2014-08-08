package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class SpawnerMinecartEntity extends MinecartEntity {
    private final MobSpawner spawner = new SpawnerMinecartEntity__80231397(this);

    public SpawnerMinecartEntity(World var1) {
        super(var1);
    }

    public SpawnerMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.SPAWNER;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.MOB_SPAWNER.defaultState();
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.spawner.readNbt(var1);
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        this.spawner.writeNbt(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        this.spawner.doEvent(var1);
    }

    @Override
    public void tick() {
        super.tick();
        this.spawner.tick();
    }

    @Environment(EnvType.CLIENT)
    public MobSpawner getSpawner() {
        return this.spawner;
    }
}

