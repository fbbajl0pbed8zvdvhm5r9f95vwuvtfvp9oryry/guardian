package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SpiderEntity extends HostileEntity {
    public SpiderEntity(World var1) {
        super(var1);
        this.texture = "/mob/spider.png";
        this.setBounds(1.4F, 0.9F);
        this.field_3352 = 0.8F;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            this.setCanClimb(this.horizontalCollision);
        }
    }

    @Override
    public int method_2599() {
        return 16;
    }

    @Override
    public double getMountedHeightOffset() {
        return this.height * 0.75 - 0.5;
    }

    @Override
    protected Entity method_2689() {
        float var1 = this.getBrightnessAtEyes(1.0F);
        if (var1 < 0.5F) {
            double var2 = 16.0;
            return this.world.getClosestVisiblePlayer(this, var2);
        } else {
            return null;
        }
    }

    @Override
    protected String getAmbientSound() {
        return "mob.spider.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.spider.say";
    }

    @Override
    protected String getDeathSound() {
        return "mob.spider.death";
    }

    @Override
    protected void method_2494(int var1, int var2, int var3, int var4) {
        this.world.playSound(this, "mob.spider.step", 0.15F, 1.0F);
    }

    @Override
    protected void method_2685(Entity var1, float var2) {
        float var3 = this.getBrightnessAtEyes(1.0F);
        if (var3 > 0.5F && this.random.nextInt(100) == 0) {
            this.field_3415 = null;
        } else {
            if (!(var2 > 2.0F) || !(var2 < 6.0F) || this.random.nextInt(10) != 0) {
                super.method_2685(var1, var2);
            } else if (this.onGround) {
                double var4 = var1.x - this.x;
                double var6 = var1.z - this.z;
                float var8 = MathHelper.sqrt(var4 * var4 + var6 * var6);
                this.velocityX = var4 / var8 * 0.5 * 0.8F + this.velocityX * 0.2F;
                this.velocityZ = var6 / var8 * 0.5 * 0.8F + this.velocityZ * 0.2F;
                this.velocityY = 0.4F;
            }
        }
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.STRING.id;
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
        super.method_2587(var1, var2);
        if (var1 && (this.random.nextInt(3) == 0 || this.random.nextInt(1 + var2) > 0)) {
            this.method_2526(Item.SPIDER_EYE.id, 1);
        }
    }

    @Override
    public boolean method_2660() {
        return this.getCanClimb();
    }

    @Override
    public void setInWeb() {
    }

    @Environment(EnvType.CLIENT)
    public float method_3101() {
        return 1.0F;
    }

    @Override
    public EntityGroup getEntityGroup() {
        return EntityGroup.ARTHROPOD;
    }

    @Override
    public boolean shouldApplyEffect(StatusEffectInstance var1) {
        return var1.getEffectId() == StatusEffect.POISON.id ? false : super.shouldApplyEffect(var1);
    }

    public boolean getCanClimb() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setCanClimb(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.dataTracker.setProperty(16, var2);
    }

    @Override
    public void method_4475() {
        if (this.world.random.nextInt(100) == 0) {
            SkeletonEntity var1 = new SkeletonEntity(this.world);
            var1.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            var1.method_4475();
            this.world.spawnEntity(var1);
            var1.startRiding(this);
        }
    }
}

