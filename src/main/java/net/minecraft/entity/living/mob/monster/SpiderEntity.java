package net.minecraft.entity.living.mob.monster;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WallClimberPathNavigation;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class SpiderEntity extends MonsterEntity {
    public SpiderEntity(World var1) {
        super(var1);
        this.setSize(1.4F, 0.9F);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(3, new PounceAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(4, new SpiderEntity__SpiderAttackGoal(this, PlayerEntity.class));
        this.goalSelector.addGoal(4, new SpiderEntity__SpiderAttackGoal(this, IronGolemEntity.class));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new SpiderEntity__TargetGoal(this, PlayerEntity.class));
        this.targetSelector.addGoal(3, new SpiderEntity__TargetGoal(this, IronGolemEntity.class));
    }

    @Override
    public double getMountHeight() {
        return this.height * 0.5F;
    }

    @Override
    protected PathNavigation createNavigation(World var1) {
        return new WallClimberPathNavigation(this, var1);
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
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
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
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        if (this.world.random.nextInt(100) == 0) {
            SkeletonEntity var3 = new SkeletonEntity(this.world);
            var3.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            var3.initialize(var1, null);
            this.world.addEntity(var3);
            var3.startRiding(this);
        }

        if (var2 == null) {
            var2 = new SpiderEntity__Data();
            if (this.world.getDifficulty() == Difficulty.HARD && this.world.random.nextFloat() < 0.1F * var1.getMultiplier()) {
                ((SpiderEntity__Data)var2).setEffect(this.world.random);
            }
        }

        if (var2 instanceof SpiderEntity__Data) {
            int var5 = ((SpiderEntity__Data)var2).effect;
            if (var5 > 0 && StatusEffect.BY_ID[var5] != null) {
                this.addStatusEffect(new StatusEffectInstance(var5, Integer.MAX_VALUE));
            }
        }

        return var2;
    }

    @Override
    public float getEyeHeight() {
        return 0.65F;
    }
}

