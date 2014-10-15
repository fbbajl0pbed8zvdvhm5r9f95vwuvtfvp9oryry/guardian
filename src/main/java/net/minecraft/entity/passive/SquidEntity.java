package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2632;
import net.minecraft.block.material.Material;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SquidEntity extends WaterCreatureEntity {
    public float tiltAngle;
    public float prevTiltAngle;
    public float rollAngle;
    public float prevRollAngle;
    public float thrustTimer;
    public float prevThrustTimer;
    public float tentacleAngle;
    public float prevTentacleAngle;
    private float constantVelocityRate;
    private float thrustTimerSpeed;
    private float turningSpeed;
    private float constantVelocityX;
    private float constantVelocityY;
    private float constantVelocityZ;

    public SquidEntity(World var1) {
        super(var1);
        this.setBounds(0.95F, 0.95F);
        this.random.setSeed(1 + this.getEntityId());
        this.thrustTimerSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
        this.goals.add(0, new class_2632(this));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(10.0);
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.5F;
    }

    @Override
    protected String getAmbientSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected Item getDefaultDrop() {
        return null;
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(3 + var2) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(new ItemStack(Items.DYE, 1, DyeColor.BLACK.getSwappedId()), 0.0F);
        }
    }

    @Override
    public boolean isTouchingWater() {
        return this.world.method_3610(this.getBoundingBox().expand(0.0, -0.6F, 0.0), Material.WATER, this);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        this.prevTiltAngle = this.tiltAngle;
        this.prevRollAngle = this.rollAngle;
        this.prevThrustTimer = this.thrustTimer;
        this.prevTentacleAngle = this.tentacleAngle;
        this.thrustTimer = this.thrustTimer + this.thrustTimerSpeed;
        if (this.thrustTimer > Math.PI * 2) {
            if (this.world.isClient) {
                this.thrustTimer = (float) (Math.PI * 2);
            } else {
                this.thrustTimer = (float)(this.thrustTimer - (Math.PI * 2));
                if (this.random.nextInt(10) == 0) {
                    this.thrustTimerSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
                }

                this.world.sendEntityStatus(this, (byte)19);
            }
        }

        if (this.touchingWater) {
            if (this.thrustTimer < (float) Math.PI) {
                float var1 = this.thrustTimer / (float) Math.PI;
                this.tentacleAngle = MathHelper.sin(var1 * var1 * (float) Math.PI) * (float) Math.PI * 0.25F;
                if (var1 > 0.75) {
                    this.constantVelocityRate = 1.0F;
                    this.turningSpeed = 1.0F;
                } else {
                    this.turningSpeed *= 0.8F;
                }
            } else {
                this.tentacleAngle = 0.0F;
                this.constantVelocityRate *= 0.9F;
                this.turningSpeed *= 0.99F;
            }

            if (!this.world.isClient) {
                this.velocityX = this.constantVelocityX * this.constantVelocityRate;
                this.velocityY = this.constantVelocityY * this.constantVelocityRate;
                this.velocityZ = this.constantVelocityZ * this.constantVelocityRate;
            }

            float var2 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.bodyYaw = this.bodyYaw + (-((float)MathHelper.atan2(this.velocityX, this.velocityZ)) * 180.0F / (float) Math.PI - this.bodyYaw) * 0.1F;
            this.yaw = this.bodyYaw;
            this.rollAngle = (float)(this.rollAngle + Math.PI * this.turningSpeed * 1.5);
            this.tiltAngle = this.tiltAngle + (-((float)MathHelper.atan2(var2, this.velocityY)) * 180.0F / (float) Math.PI - this.tiltAngle) * 0.1F;
        } else {
            this.tentacleAngle = MathHelper.abs(MathHelper.sin(this.thrustTimer)) * (float) Math.PI * 0.25F;
            if (!this.world.isClient) {
                this.velocityX = 0.0;
                this.velocityY -= 0.08;
                this.velocityY *= 0.98F;
                this.velocityZ = 0.0;
            }

            this.tiltAngle = (float)(this.tiltAngle + (-90.0F - this.tiltAngle) * 0.02);
        }
    }

    @Override
    public void travel(float var1, float var2) {
        this.move(this.velocityX, this.velocityY, this.velocityZ);
    }

    @Override
    public boolean canSpawn() {
        return this.y > 45.0 && this.y < 63.0 && super.canSpawn();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 19) {
            this.thrustTimer = 0.0F;
        } else {
            super.handleStatus(var1);
        }
    }

    public void setConstantVelocity(float var1, float var2, float var3) {
        this.constantVelocityX = var1;
        this.constantVelocityY = var2;
        this.constantVelocityZ = var3;
    }

    public boolean hasConstantVelocity() {
        return this.constantVelocityX != 0.0F || this.constantVelocityY != 0.0F || this.constantVelocityZ != 0.0F;
    }
}

