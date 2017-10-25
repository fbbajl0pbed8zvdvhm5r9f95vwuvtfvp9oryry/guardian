package net.minecraft.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

public class PlayerAbilities {
    public boolean invulnerable;
    public boolean flying;
    public boolean canFly;
    public boolean creativeMode;
    public boolean canModifyWorld = true;
    private double flySpeed = 0.05F;
    private float walkSpeed = 0.1F;

    public void writeNbt(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putBoolean("invulnerable", this.invulnerable);
        nbtCompound2.putBoolean("flying", this.flying);
        nbtCompound2.putBoolean("mayfly", this.canFly);
        nbtCompound2.putBoolean("instabuild", this.creativeMode);
        nbtCompound2.putBoolean("mayBuild", this.canModifyWorld);
        nbtCompound2.putFloat("flySpeed", (float)this.flySpeed);
        nbtCompound2.putFloat("walkSpeed", this.walkSpeed);
        nbtCompound.put("abilities", nbtCompound2);
    }

    public void readNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("abilities", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("abilities");
            this.invulnerable = nbtCompound2.getBoolean("invulnerable");
            this.flying = nbtCompound2.getBoolean("flying");
            this.canFly = nbtCompound2.getBoolean("mayfly");
            this.creativeMode = nbtCompound2.getBoolean("instabuild");
            if (nbtCompound2.contains("flySpeed", 99)) {
                this.flySpeed = nbtCompound2.getFloat("flySpeed");
                this.walkSpeed = nbtCompound2.getFloat("walkSpeed");
            }

            if (nbtCompound2.contains("mayBuild", 1)) {
                this.canModifyWorld = nbtCompound2.getBoolean("mayBuild");
            }
        }
    }

    public float getFlySpeed() {
        return (float)this.flySpeed;
    }

    @Environment(EnvType.CLIENT)
    public void setFlySpeed(double d) {
        this.flySpeed = d;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    @Environment(EnvType.CLIENT)
    public void setWalkSpeed(float f) {
        this.walkSpeed = f;
    }
}

