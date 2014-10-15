package net.minecraft.entity.living.mob.monster;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SilverfishEntity extends MonsterEntity {
    private SilverfishEntity__WakeUpFriendsGoal wakeUpFriendsGoal;

    public SilverfishEntity(World var1) {
        super(var1);
        this.setSize(0.4F, 0.3F);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(3, this.wakeUpFriendsGoal = new SilverfishEntity__WakeUpFriendsGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, PlayerEntity.class, 1.0, false));
        this.goalSelector.addGoal(5, new SilverfishEntity__InfestStoneGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true));
        this.targetSelector.addGoal(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    public double getRideHeight() {
        return 0.2;
    }

    @Override
    public float getEyeHeight() {
        return 0.1F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(1.0);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected String getAmbientSound() {
        return "mob.silverfish.say";
    }

    @Override
    protected String getHurtSound() {
        return "mob.silverfish.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.silverfish.kill";
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (var1 instanceof EntityDamageSource || var1 == DamageSource.MAGIC) {
            this.wakeUpFriendsGoal.onDamaged();
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.silverfish.step", 0.15F, 1.0F);
    }

    @Override
    protected Item getDropItem() {
        return null;
    }

    @Override
    public void tick() {
        this.bodyYaw = this.yaw;
        super.tick();
    }

    @Override
    public float getPathfindingFavor(BlockPos var1) {
        return this.world.getBlockState(var1.down()).getBlock() == Blocks.STONE ? 10.0F : super.getPathfindingFavor(var1);
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        if (super.canSpawn()) {
            PlayerEntity var1 = this.world.getNearestPlayer(this, 5.0);
            return var1 == null;
        } else {
            return false;
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }
}

