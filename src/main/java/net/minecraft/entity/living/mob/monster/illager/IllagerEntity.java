package net.minecraft.entity.living.mob.monster.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_2450671;
import net.minecraft.unmapped.C_3095931;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class IllagerEntity extends C_3095931 {
    protected IllagerEntity(EntityType<? extends IllagerEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(2, new IllagerEntity.C_9724432(this));
    }

    @Override
    protected void mobAiTick() {
        if (!this.isNoAi()) {
            if (((ServerWorld)this.world).m_7571392(new BlockPos(this))) {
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
        f_2145304,
        f_9915739,
        f_2216569;
    }

    class C_9724432 extends C_2450671 {
        public C_9724432(C_3095931 c_3095931) {
            super(c_3095931, false);
        }

        @Override
        public boolean canStart() {
            return super.canStart() && IllagerEntity.this.m_7319228();
        }
    }
}

