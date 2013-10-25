package net.minecraft.entity.passive;

import net.minecraft.block.material.Material;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
        this.thrustTimerSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(10.0);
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
        return Item.byRawId(0);
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(3 + var2) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(new ItemStack(Items.DYE, 1, 0), 0.0F);
        }
    }

    @Override
    public boolean isTouchingWater() {
        return this.world.method_3610(this.boundingBox.expand(0.0, -0.6F, 0.0), Material.WATER, this);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        this.prevTiltAngle = this.tiltAngle;
        this.prevRollAngle = this.rollAngle;
        this.prevThrustTimer = this.thrustTimer;
        this.prevTentacleAngle = this.tentacleAngle;
        this.thrustTimer = this.thrustTimer + this.thrustTimerSpeed;
        if (this.thrustTimer > (float) (Math.PI * 2)) {
            this.thrustTimer -= (float) (Math.PI * 2);
            if (this.random.nextInt(10) == 0) {
                this.thrustTimerSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
            }
        }

        if (this.isTouchingWater()) {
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
            this.bodyYaw = this.bodyYaw + (-((float)Math.atan2(this.velocityX, this.velocityZ)) * 180.0F / (float) Math.PI - this.bodyYaw) * 0.1F;
            this.yaw = this.bodyYaw;
            this.rollAngle = this.rollAngle + (float) Math.PI * this.turningSpeed * 1.5F;
            this.tiltAngle = this.tiltAngle + (-((float)Math.atan2(var2, this.velocityY)) * 180.0F / (float) Math.PI - this.tiltAngle) * 0.1F;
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
    protected void tickNewAi() {
        this.despawnCounter++;
        if (this.despawnCounter > 100) {
            this.constantVelocityX = this.constantVelocityY = this.constantVelocityZ = 0.0F;
        } else if (this.random.nextInt(50) == 0
            || !this.touchingWater
            || this.constantVelocityX == 0.0F && this.constantVelocityY == 0.0F && this.constantVelocityZ == 0.0F) {
            float var1 = this.random.nextFloat() * (float) Math.PI * 2.0F;
            this.constantVelocityX = MathHelper.cos(var1) * 0.2F;
            this.constantVelocityY = -0.1F + this.random.nextFloat() * 0.2F;
            this.constantVelocityZ = MathHelper.sin(var1) * 0.2F;
        }

        this.checkDespawn();
    }

    @Override
    public boolean canSpawn() {
        return this.y > 45.0 && this.y < 63.0 && super.canSpawn();
    }
}

