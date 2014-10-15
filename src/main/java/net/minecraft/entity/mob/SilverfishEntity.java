package net.minecraft.entity.mob;

import net.minecraft.class_2654;
import net.minecraft.class_2655;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SilverfishEntity extends HostileEntity {
    private class_2655 field_12087;

    public SilverfishEntity(World var1) {
        super(var1);
        this.setBounds(0.4F, 0.3F);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(3, this.field_12087 = new class_2655(this));
        this.goals.add(4, new MeleeAttackGoal(this, PlayerEntity.class, 1.0, false));
        this.goals.add(5, new class_2654(this));
        this.attackGoals.add(1, new RevengeGoal(this, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    public double getHeightOffset() {
        return 0.2;
    }

    @Override
    public float getEyeHeight() {
        return 0.1F;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.25);
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.0);
    }

    @Override
    protected boolean canClimb() {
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
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (var1 instanceof EntityDamageSource || var1 == DamageSource.MAGIC) {
            this.field_12087.method_11212();
        }

        return super.damage(var1, var2);
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.silverfish.step", 0.15F, 1.0F);
    }

    @Override
    protected Item getDefaultDrop() {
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
    protected boolean method_3087() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        if (super.canSpawn()) {
            PlayerEntity var1 = this.world.getClosestPlayer(this, 5.0);
            return var1 == null;
        } else {
            return false;
        }
    }

    @Override
    public EntityGroup getGroup() {
        return EntityGroup.ARTHROPOD;
    }
}

