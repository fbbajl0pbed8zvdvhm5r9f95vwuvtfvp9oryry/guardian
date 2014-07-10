package net.minecraft.block.entity;

import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Tickable;

public class MobSpawnerBlockEntity extends BlockEntity implements Tickable {
    private final MobSpawner spawner = new MobSpawnerBlockEntity__69703554(this);

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.spawner.readNbt(var1);
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        this.spawner.writeNbt(var1);
    }

    @Override
    public void tick() {
        this.spawner.tick();
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        var1.remove("SpawnPotentials");
        return new BlockEntityUpdateS2CPacket(this.pos, 1, var1);
    }

    @Override
    public boolean doEvent(int var1, int var2) {
        return this.spawner.doEvent(var1) ? true : super.doEvent(var1, var2);
    }

    public MobSpawner getSpawner() {
        return this.spawner;
    }
}

