package net.minecraft.world.entity.player;

import net.minecraft.nbt.CompoundTag;

public class Abilities {
    private static final boolean DEFAULT_INVULNERABLE = false;
    private static final boolean DEFAULY_FLYING = false;
    private static final boolean DEFAULT_MAY_FLY = false;
    private static final boolean DEFAULT_INSTABUILD = false;
    private static final boolean DEFAULT_MAY_BUILD = true;
    private static final float DEFAULT_FLYING_SPEED = 0.05F;
    private static final float DEFAULT_WALKING_SPEED = 0.1F;
    public boolean invulnerable;
    public boolean flying;
    public boolean mayfly;
    public boolean instabuild;
    public boolean mayBuild = true;
    private float flyingSpeed = 0.05F;
    private float walkingSpeed = 0.1F;

    public void addSaveData(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = new CompoundTag();
        compoundTag2.putBoolean("invulnerable", this.invulnerable);
        compoundTag2.putBoolean("flying", this.flying);
        compoundTag2.putBoolean("mayfly", this.mayfly);
        compoundTag2.putBoolean("instabuild", this.instabuild);
        compoundTag2.putBoolean("mayBuild", this.mayBuild);
        compoundTag2.putFloat("flySpeed", this.flyingSpeed);
        compoundTag2.putFloat("walkSpeed", this.walkingSpeed);
        compoundTag.put("abilities", compoundTag2);
    }

    public void loadSaveData(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = compoundTag.getCompoundOrEmpty("abilities");
        this.invulnerable = compoundTag2.getBooleanOr("invulnerable", false);
        this.flying = compoundTag2.getBooleanOr("flying", false);
        this.mayfly = compoundTag2.getBooleanOr("mayfly", false);
        this.instabuild = compoundTag2.getBooleanOr("instabuild", false);
        this.flyingSpeed = compoundTag2.getFloatOr("flySpeed", 0.05F);
        this.walkingSpeed = compoundTag2.getFloatOr("walkSpeed", 0.1F);
        this.mayBuild = compoundTag2.getBooleanOr("mayBuild", true);
    }

    public float getFlyingSpeed() {
        return this.flyingSpeed;
    }

    public void setFlyingSpeed(float f) {
        this.flyingSpeed = f;
    }

    public float getWalkingSpeed() {
        return this.walkingSpeed;
    }

    public void setWalkingSpeed(float f) {
        this.walkingSpeed = f;
    }
}

