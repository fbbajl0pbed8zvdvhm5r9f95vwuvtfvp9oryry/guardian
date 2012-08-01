package net.minecraft.entity.mob.passive;

import net.minecraft.entity.mob.PathFinderMobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathFinderMobEntity {
    public PassiveEntity(World var1) {
        super(var1);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(12, new Integer(0));
    }

    public int getBreedingAge() {
        return this.syncedData.getInt(12);
    }

    public void setBreedingAge(int var1) {
        this.syncedData.update(12, var1);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("Age", this.getBreedingAge());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setBreedingAge(var1.getInt("Age"));
    }

    @Override
    public void mobTick() {
        super.mobTick();
        int var1 = this.getBreedingAge();
        if (var1 < 0) {
            this.setBreedingAge(++var1);
        } else if (var1 > 0) {
            this.setBreedingAge(--var1);
        }
    }

    @Override
    public boolean isBaby() {
        return this.getBreedingAge() < 0;
    }
}

