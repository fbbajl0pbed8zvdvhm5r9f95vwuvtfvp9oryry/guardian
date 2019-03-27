package net.minecraft.entity.living.mob.monster.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_12648564;
import net.minecraft.unmapped.C_53420757;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class IllagerEntity extends C_53420757 {
    protected IllagerEntity(EntityType<? extends IllagerEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(2, new IllagerEntity.C_23828683(this));
    }

    @Override
    protected void mobAiTick() {
        if (!this.isNoAi()) {
            if (((ServerWorld)this.world).m_87713093(new BlockPos(this))) {
                ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
            } else {
                ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(false);
            }
        }

        super.mobAiTick();
    }

    @Override
    public MobType getMobType() {
        return MobType.ILLAGER;
    }

    @Environment(EnvType.CLIENT)
    public IllagerEntity.ArmPosition getArmPosition() {
        return IllagerEntity.ArmPosition.CROSSED;
    }

    @Environment(EnvType.CLIENT)
    public enum ArmPosition {
        CROSSED,
        ATTACKING,
        SPELLCASTING,
        BOW_AND_ARROW,
        CROSSBOW_HOLD,
        CROSSBOW_CHARGE,
        CELEBRATING;
    }

    class C_23828683 extends C_12648564 {
        public C_23828683(C_53420757 c_53420757) {
            super(c_53420757, false);
        }

        @Override
        public boolean canStart() {
            return super.canStart() && IllagerEntity.this.m_68664768();
        }
    }
}

