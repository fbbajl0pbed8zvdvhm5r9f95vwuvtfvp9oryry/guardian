package net.minecraft.entity.player;

import net.minecraft.nbt.NbtCompound;

public class PlayerAbilities {
    private static final boolean field_57716 = false;
    private static final boolean field_57717 = false;
    private static final boolean field_57718 = false;
    private static final boolean field_57719 = false;
    private static final boolean field_57720 = true;
    private static final float field_57721 = 0.05F;
    private static final float field_57722 = 0.1F;
    public boolean invulnerable;
    public boolean flying;
    public boolean allowFlying;
    public boolean creativeMode;
    public boolean allowModifyWorld = true;
    private float flySpeed = 0.05F;
    private float walkSpeed = 0.1F;

    public void writeNbt(NbtCompound nbt) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putBoolean("invulnerable", this.invulnerable);
        nbtCompound.putBoolean("flying", this.flying);
        nbtCompound.putBoolean("mayfly", this.allowFlying);
        nbtCompound.putBoolean("instabuild", this.creativeMode);
        nbtCompound.putBoolean("mayBuild", this.allowModifyWorld);
        nbtCompound.putFloat("flySpeed", this.flySpeed);
        nbtCompound.putFloat("walkSpeed", this.walkSpeed);
        nbt.put("abilities", nbtCompound);
    }

    public void readNbt(NbtCompound nbt) {
        NbtCompound nbtCompound = nbt.method_68568("abilities");
        this.invulnerable = nbtCompound.method_68566("invulnerable", false);
        this.flying = nbtCompound.method_68566("flying", false);
        this.allowFlying = nbtCompound.method_68566("mayfly", false);
        this.creativeMode = nbtCompound.method_68566("instabuild", false);
        this.flySpeed = nbtCompound.getFloat("flySpeed", 0.05F);
        this.walkSpeed = nbtCompound.getFloat("walkSpeed", 0.1F);
        this.allowModifyWorld = nbtCompound.method_68566("mayBuild", true);
    }

    public float getFlySpeed() {
        return this.flySpeed;
    }

    public void setFlySpeed(float flySpeed) {
        this.flySpeed = flySpeed;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    public void setWalkSpeed(float walkSpeed) {
        this.walkSpeed = walkSpeed;
    }
}

