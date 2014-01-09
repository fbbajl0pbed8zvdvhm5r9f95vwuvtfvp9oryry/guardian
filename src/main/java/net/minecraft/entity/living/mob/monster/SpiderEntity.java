package net.minecraft.entity.living.mob.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.MobType;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class SpiderEntity extends MonsterEntity {
    public SpiderEntity(World var1) {
        super(var1);
        this.setSize(1.4F, 0.9F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, new Byte((byte)0));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient) {
            this.setClimbingWall(this.collidingHorizontally);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(16.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.8F);
    }

    @Override
    protected Entity findTarget() {
        float var1 = this.getBrightness(1.0F);
        if (var1 < 0.5F) {
            double var2 = 16.0;
            return this.world.getNearestPlayerToAttack(this, var2);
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
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.spider.step", 0.15F, 1.0F);
    }

    @Override
    protected void targetInSight(Entity var1, float var2) {
        float var3 = this.getBrightness(1.0F);
        if (var3 > 0.5F && this.random.nextInt(100) == 0) {
            this.walkTarget = null;
        } else {
            if (!(var2 > 2.0F) || !(var2 < 6.0F) || this.random.nextInt(10) != 0) {
                super.targetInSight(var1, var2);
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
    protected Item getDropItem() {
        return Items.STRING;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        super.dropItems(var1, var2);
        if (var1 && (this.random.nextInt(3) == 0 || this.random.nextInt(1 + var2) > 0)) {
            this.dropItem(Items.SPIDER_EYE, 1);
        }
    }

    @Override
    public boolean isClimbing() {
        return this.isClimbingWall();
    }

    @Override
    public void onCobwebCollision() {
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    public boolean canHaveStatusEffect(StatusEffectInstance var1) {
        return var1.getId() == StatusEffect.POISON.id ? false : super.canHaveStatusEffect(var1);
    }

    public boolean isClimbingWall() {
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    public void setClimbingWall(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.syncedData.update(16, var2);
    }

    @Override
    public EntityData initialize(EntityData var1) {
        var1 = super.initialize(var1);
        if (this.world.random.nextInt(100) == 0) {
            SkeletonEntity var2 = new SkeletonEntity(this.world);
            var2.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            var2.initialize(null);
            this.world.addEntity(var2);
            var2.startRiding(this);
        }

        if (var1 == null) {
            var1 = new SpiderEntity__Data();
            if (this.world.getDifficulty() == Difficulty.HARD && this.world.random.nextFloat() < 0.1F * this.world.getLocalDifficulty(this.x, this.y, this.z)) {
                ((SpiderEntity__Data)var1).setEffect(this.world.random);
            }
        }

        if (var1 instanceof SpiderEntity__Data) {
            int var4 = ((SpiderEntity__Data)var1).effect;
            if (var4 > 0 && StatusEffect.BY_ID[var4] != null) {
                this.addStatusEffect(new StatusEffectInstance(var4, Integer.MAX_VALUE));
            }
        }

        return var1;
    }
}

