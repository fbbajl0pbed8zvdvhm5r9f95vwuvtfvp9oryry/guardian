package net.minecraft.client.entity.mob.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.StringUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RemoteClientPlayerEntity extends PlayerEntity {
    private boolean usingItem = false;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;

    public RemoteClientPlayerEntity(World var1, String var2) {
        super(var1);
        this.name = var2;
        this.eyeHeight = 0.0F;
        this.stepHeight = 0.0F;
        if (var2 != null && var2.length() > 0) {
            this.skin = "http://skins.minecraft.net/MinecraftSkins/" + StringUtils.stripFormatting(var2) + ".png";
        }

        this.noClip = true;
        this.sleepingCameraOffsetY = 0.25F;
        this.viewDistanceScaling = 10.0;
    }

    @Override
    protected void setEyeHeight() {
        this.eyeHeight = 0.0F;
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        return true;
    }

    @Override
    public void lerpPositionAndAngles(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.lerpX = var1;
        this.lerpY = var3;
        this.lerpZ = var5;
        this.lerpYaw = var7;
        this.lerpPitch = var8;
        this.lerpSteps = var9;
    }

    @Override
    public void prepareCape() {
        this.cape = "http://skins.minecraft.net/MinecraftCloaks/" + StringUtils.stripFormatting(this.name) + ".png";
        this.cape = this.cape;
    }

    @Override
    public void tick() {
        this.sleepingCameraOffsetY = 0.0F;
        super.tick();
        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double var1 = this.x - this.lastX;
        double var3 = this.z - this.lastZ;
        float var5 = MathHelper.sqrt(var1 * var1 + var3 * var3) * 4.0F;
        if (var5 > 1.0F) {
            var5 = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (var5 - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
        if (!this.usingItem && this.isUsingItem() && this.inventory.items[this.inventory.selectedSlot] != null) {
            ItemStack var6 = this.inventory.items[this.inventory.selectedSlot];
            this.setItemInUse(this.inventory.items[this.inventory.selectedSlot], Item.BY_ID[var6.id].getUseDuration(var6));
            this.usingItem = true;
        } else if (this.usingItem && !this.isUsingItem()) {
            this.clearItemInUse();
            this.usingItem = false;
        }
    }

    @Override
    public float getShadowHeightOffset() {
        return 0.0F;
    }

    @Override
    public void mobTick() {
        super.aiTick();
        if (this.lerpSteps > 0) {
            double var1 = this.x + (this.lerpX - this.x) / this.lerpSteps;
            double var3 = this.y + (this.lerpY - this.y) / this.lerpSteps;
            double var5 = this.z + (this.lerpZ - this.z) / this.lerpSteps;
            double var7 = this.lerpYaw - this.yaw;

            while (var7 < -180.0) {
                var7 += 360.0;
            }

            while (var7 >= 180.0) {
                var7 -= 360.0;
            }

            this.yaw = (float)(this.yaw + var7 / this.lerpSteps);
            this.pitch = (float)(this.pitch + (this.lerpPitch - this.pitch) / this.lerpSteps);
            this.lerpSteps--;
            this.setPosition(var1, var3, var5);
            this.setRotation(this.yaw, this.pitch);
        }

        this.lastBob = this.bob;
        float var9 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        float var2 = (float)Math.atan(-this.velocityY * 0.2F) * 15.0F;
        if (var9 > 0.1F) {
            var9 = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0) {
            var9 = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0) {
            var2 = 0.0F;
        }

        this.bob = this.bob + (var9 - this.bob) * 0.4F;
        this.tilt = this.tilt + (var2 - this.tilt) * 0.8F;
    }

    @Override
    public void setEquipment(int var1, ItemStack var2) {
        if (var1 == 0) {
            this.inventory.items[this.inventory.selectedSlot] = var2;
        } else {
            this.inventory.armor[var1 - 1] = var2;
        }
    }

    @Override
    public float getEyeHeight() {
        return 1.82F;
    }

    @Override
    public void sendMessage(String var1) {
        Minecraft.getInstance().gui.getChat().addMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return false;
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(MathHelper.floor(this.x + 0.5), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z + 0.5));
    }
}

