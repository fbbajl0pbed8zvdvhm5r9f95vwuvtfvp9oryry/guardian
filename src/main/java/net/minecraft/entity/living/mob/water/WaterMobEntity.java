package net.minecraft.entity.living.mob.water;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class WaterMobEntity extends PathFinderMobEntity {
    protected WaterMobEntity(EntityType<? extends WaterMobEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    protected boolean m_43670345(WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos) {
        return worldAccess.getFluidState(blockPos).is(FluidTags.WATER);
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    public boolean canDespawn(double d) {
        return true;
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        return 1 + this.world.random.nextInt(3);
    }

    protected void tickBreathAboveWater(int i) {
        if (this.isAlive() && !this.isInWaterOrInBubbleColumn()) {
            this.setBreath(i - 1);
            if (this.getBreath() == -20) {
                this.setBreath(0);
                this.takeDamage(DamageSource.DROWN, 2.0F);
            }
        } else {
            this.setBreath(300);
        }
    }

    @Override
    public void baseTick() {
        int i = this.getBreath();
        super.baseTick();
        this.tickBreathAboveWater(i);
    }

    @Override
    public boolean hasLiquidCollision() {
        return false;
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }
}

