package net.minecraft.entity.living.mob.water;

import net.minecraft.block.material.Material;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SquidEntity extends WaterMobEntity {
    public float bodyPitch;
    public float lastBodyPitch;
    public float bodyRoll;
    public float lastBodyRoll;
    public float tentacleMovement;
    public float lastTentacleMovement;
    public float tentacleRotation;
    public float lastTentacleRotation;
    private float speed;
    private float tentacleSpeed;
    private float rotationSpeed;
    private float targetX;
    private float targetY;
    private float targetZ;

    public SquidEntity(World var1) {
        super(var1);
        this.setSize(0.95F, 0.95F);
        this.tentacleSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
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
    protected Item getDropItem() {
        return Item.byId(0);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(3 + var2) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(new ItemStack(Items.DYE, 1, 0), 0.0F);
        }
    }

    @Override
    public boolean isInWater() {
        return this.world.applyLiquidDrag(this.shape.grown(0.0, -0.6F, 0.0), Material.WATER, this);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.lastBodyPitch = this.bodyPitch;
        this.lastBodyRoll = this.bodyRoll;
        this.lastTentacleMovement = this.tentacleMovement;
        this.lastTentacleRotation = this.tentacleRotation;
        this.tentacleMovement = this.tentacleMovement + this.tentacleSpeed;
        if (this.tentacleMovement > Math.PI * 2) {
            this.tentacleMovement = (float)(this.tentacleMovement - (Math.PI * 2));
            if (this.random.nextInt(10) == 0) {
                this.tentacleSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
            }
        }

        if (this.isInWater()) {
            if (this.tentacleMovement < (float) Math.PI) {
                float var1 = this.tentacleMovement / (float) Math.PI;
                this.tentacleRotation = MathHelper.sin(var1 * var1 * (float) Math.PI) * (float) Math.PI * 0.25F;
                if (var1 > 0.75) {
                    this.speed = 1.0F;
                    this.rotationSpeed = 1.0F;
                } else {
                    this.rotationSpeed *= 0.8F;
                }
            } else {
                this.tentacleRotation = 0.0F;
                this.speed *= 0.9F;
                this.rotationSpeed *= 0.99F;
            }

            if (!this.world.isClient) {
                this.velocityX = this.targetX * this.speed;
                this.velocityY = this.targetY * this.speed;
                this.velocityZ = this.targetZ * this.speed;
            }

            float var2 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.bodyYaw = this.bodyYaw + (-((float)Math.atan2(this.velocityX, this.velocityZ)) * 180.0F / (float) Math.PI - this.bodyYaw) * 0.1F;
            this.yaw = this.bodyYaw;
            this.bodyRoll = (float)(this.bodyRoll + Math.PI * this.rotationSpeed * 1.5);
            this.bodyPitch = this.bodyPitch + (-((float)Math.atan2(var2, this.velocityY)) * 180.0F / (float) Math.PI - this.bodyPitch) * 0.1F;
        } else {
            this.tentacleRotation = MathHelper.abs(MathHelper.sin(this.tentacleMovement)) * (float) Math.PI * 0.25F;
            if (!this.world.isClient) {
                this.velocityX = 0.0;
                this.velocityY -= 0.08;
                this.velocityY *= 0.98F;
                this.velocityZ = 0.0;
            }

            this.bodyPitch = (float)(this.bodyPitch + (-90.0F - this.bodyPitch) * 0.02);
        }
    }

    @Override
    public void moveRelative(float var1, float var2) {
        this.move(this.velocityX, this.velocityY, this.velocityZ);
    }

    @Override
    protected void aiTick() {
        this.farFromPlayerTicks++;
        if (this.farFromPlayerTicks > 100) {
            this.targetX = this.targetY = this.targetZ = 0.0F;
        } else if (this.random.nextInt(50) == 0 || !this.inWater || this.targetX == 0.0F && this.targetY == 0.0F && this.targetZ == 0.0F) {
            float var1 = this.random.nextFloat() * (float) Math.PI * 2.0F;
            this.targetX = MathHelper.cos(var1) * 0.2F;
            this.targetY = -0.1F + this.random.nextFloat() * 0.2F;
            this.targetZ = MathHelper.sin(var1) * 0.2F;
        }

        this.checkDespawn();
    }

    @Override
    public boolean canSpawn() {
        return this.y > 45.0 && this.y < 63.0 && super.canSpawn();
    }
}

