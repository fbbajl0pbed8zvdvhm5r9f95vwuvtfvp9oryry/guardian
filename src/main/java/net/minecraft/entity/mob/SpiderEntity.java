package net.minecraft.entity.mob;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.class_1716;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class SpiderEntity extends HostileEntity {
    public SpiderEntity(World var1) {
        super(var1);
        this.setBounds(1.4F, 0.9F);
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
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(16.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.8F);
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
    protected void method_2494(int var1, int var2, int var3, Block var4) {
        this.playSound("mob.spider.step", 0.15F, 1.0F);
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
    protected Item getDefaultDrop() {
        return Items.STRING;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        super.dropLoot(var1, var2);
        if (var1 && (this.random.nextInt(3) == 0 || this.random.nextInt(1 + var2) > 0)) {
            this.dropItem(Items.SPIDER_EYE, 1);
        }
    }

    @Override
    public boolean isClimbing() {
        return this.getCanClimb();
    }

    @Override
    public void setInWeb() {
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.ARTHROPOD;
    }

    @Override
    public boolean method_2658(StatusEffectInstance var1) {
        return var1.getEffectId() == StatusEffect.POISON.id ? false : super.method_2658(var1);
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
    public EntityData method_6156(EntityData var1) {
        var1 = super.method_6156(var1);
        if (this.world.random.nextInt(100) == 0) {
            SkeletonEntity var2 = new SkeletonEntity(this.world);
            var2.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            var2.method_6156(null);
            this.world.spawnEntity(var2);
            var2.startRiding(this);
        }

        if (var1 == null) {
            var1 = new class_1716();
            if (this.world.difficulty == Difficulty.HARD && this.world.random.nextFloat() < 0.1F * this.world.getLocalDifficulty(this.x, this.y, this.z)) {
                ((class_1716)var1).method_6315(this.world.random);
            }
        }

        if (var1 instanceof class_1716) {
            int var4 = ((class_1716)var1).field_6922;
            if (var4 > 0 && StatusEffect.STATUS_EFFECTS[var4] != null) {
                this.addStatusEffect(new StatusEffectInstance(var4, Integer.MAX_VALUE));
            }
        }

        return var1;
    }
}

