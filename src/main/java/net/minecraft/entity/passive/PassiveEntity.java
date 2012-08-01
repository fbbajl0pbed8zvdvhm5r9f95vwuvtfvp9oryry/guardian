package net.minecraft.entity.passive;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public abstract class PassiveEntity extends PathAwareEntity {
    public PassiveEntity(World var1) {
        super(var1);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(12, new Integer(0));
    }

    public int age() {
        return this.dataTracker.getInt(12);
    }

    public void setAge(int var1) {
        this.dataTracker.setProperty(12, var1);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("Age", this.age());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setAge(var1.getInt("Age"));
    }

    @Override
    public void method_2651() {
        super.method_2651();
        int var1 = this.age();
        if (var1 < 0) {
            this.setAge(++var1);
        } else if (var1 > 0) {
            this.setAge(--var1);
        }
    }

    @Override
    public boolean method_2662() {
        return this.age() < 0;
    }
}

