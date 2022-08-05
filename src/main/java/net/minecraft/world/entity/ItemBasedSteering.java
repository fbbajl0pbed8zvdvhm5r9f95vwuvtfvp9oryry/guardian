package net.minecraft.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.RandomSource;

public class ItemBasedSteering {
    private static final int MIN_BOOST_TIME = 140;
    private static final int MAX_BOOST_TIME = 700;
    private final SynchedEntityData entityData;
    private final EntityDataAccessor<Integer> boostTimeAccessor;
    private final EntityDataAccessor<Boolean> hasSaddleAccessor;
    public boolean boosting;
    public int boostTime;
    public int boostTimeTotal;

    public ItemBasedSteering(SynchedEntityData entityData, EntityDataAccessor<Integer> boostTimeAccessor, EntityDataAccessor<Boolean> hasSaddleAccessor) {
        this.entityData = entityData;
        this.boostTimeAccessor = boostTimeAccessor;
        this.hasSaddleAccessor = hasSaddleAccessor;
    }

    public void onSynced() {
        this.boosting = true;
        this.boostTime = 0;
        this.boostTimeTotal = this.entityData.get(this.boostTimeAccessor);
    }

    public boolean boost(RandomSource random) {
        if (this.boosting) {
            return false;
        }

        this.boosting = true;
        this.boostTime = 0;
        this.boostTimeTotal = random.nextInt(841) + 140;
        this.entityData.set(this.boostTimeAccessor, this.boostTimeTotal);
        return true;
    }

    public void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putBoolean("Saddle", this.hasSaddle());
    }

    public void readAdditionalSaveData(CompoundTag nbt) {
        this.setSaddle(nbt.getBoolean("Saddle"));
    }

    public void setSaddle(boolean saddled) {
        this.entityData.set(this.hasSaddleAccessor, saddled);
    }

    public boolean hasSaddle() {
        return this.entityData.get(this.hasSaddleAccessor);
    }
}

