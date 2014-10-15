package net.minecraft.entity.mob;

import net.minecraft.class_2661;
import net.minecraft.class_2662;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.class_1716;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.SpiderNavigation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class SpiderEntity extends HostileEntity {
    public SpiderEntity(World var1) {
        super(var1);
        this.setBounds(1.4F, 0.9F);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(3, new PounceAtTargetGoal(this, 0.4F));
        this.goals.add(4, new class_2661(this, PlayerEntity.class));
        this.goals.add(4, new class_2661(this, IronGolemEntity.class));
        this.goals.add(5, new WanderAroundGoal(this, 0.8));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(6, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, false));
        this.attackGoals.add(2, new class_2662(this, PlayerEntity.class));
        this.attackGoals.add(3, new class_2662(this, IronGolemEntity.class));
    }

    @Override
    public double getMountedHeightOffset() {
        return this.height * 0.5F;
    }

    @Override
    protected EntityNavigation createNavigation(World var1) {
        return new SpiderNavigation(this, var1);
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
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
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
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        if (this.world.random.nextInt(100) == 0) {
            SkeletonEntity var3 = new SkeletonEntity(this.world);
            var3.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            var3.initialize(var1, null);
            this.world.spawnEntity(var3);
            var3.startRiding(this);
        }

        if (var2 == null) {
            var2 = new class_1716();
            if (this.world.getGlobalDifficulty() == Difficulty.HARD && this.world.random.nextFloat() < 0.1F * var1.getClampedLocalDifficulty()) {
                ((class_1716)var2).method_6315(this.world.random);
            }
        }

        if (var2 instanceof class_1716) {
            int var5 = ((class_1716)var2).field_6922;
            if (var5 > 0 && StatusEffect.STATUS_EFFECTS[var5] != null) {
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

