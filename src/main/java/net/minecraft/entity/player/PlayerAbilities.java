package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

public class PlayerAbilities {
    public boolean invulnerable = false;
    public boolean flying = false;
    public boolean allowFlying = false;
    public boolean creativeMode = false;
    public boolean allowModifyWorld = true;
    private float flySpeed = 0.05F;
    private float walkSpeed = 0.1F;

    public void serialize(NbtCompound var1) {
        NbtCompound var2 = new NbtCompound();
        var2.putBoolean("invulnerable", this.invulnerable);
        var2.putBoolean("flying", this.flying);
        var2.putBoolean("mayfly", this.allowFlying);
        var2.putBoolean("instabuild", this.creativeMode);
        var2.putBoolean("mayBuild", this.allowModifyWorld);
        var2.putFloat("flySpeed", this.flySpeed);
        var2.putFloat("walkSpeed", this.walkSpeed);
        var1.put("abilities", (NbtElement)var2);
    }

    public void deserialize(NbtCompound var1) {
        if (var1.contains("abilities")) {
            NbtCompound var2 = var1.getCompound("abilities");
            this.invulnerable = var2.getBoolean("invulnerable");
            this.flying = var2.getBoolean("flying");
            this.allowFlying = var2.getBoolean("mayfly");
            this.creativeMode = var2.getBoolean("instabuild");
            if (var2.contains("flySpeed")) {
                this.flySpeed = var2.getFloat("flySpeed");
                this.walkSpeed = var2.getFloat("walkSpeed");
            }

            if (var2.contains("mayBuild")) {
                this.allowModifyWorld = var2.getBoolean("mayBuild");
            }
        }
    }

    public float getFlySpeed() {
        return this.flySpeed;
    }

    @Environment(EnvType.CLIENT)
    public void setFlySpeed(float var1) {
        this.flySpeed = var1;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    @Environment(EnvType.CLIENT)
    public void setWalkSpeed(float var1) {
        this.walkSpeed = var1;
    }
}

