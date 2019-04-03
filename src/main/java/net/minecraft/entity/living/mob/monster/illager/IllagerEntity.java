package net.minecraft.entity.living.mob.monster.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.unmapped.C_12648564;
import net.minecraft.unmapped.C_53420757;
import net.minecraft.world.World;

public abstract class IllagerEntity extends C_53420757 {
    protected IllagerEntity(EntityType<? extends IllagerEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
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

    public class C_23828683 extends C_12648564 {
        public C_23828683(C_53420757 c_53420757) {
            super(c_53420757, false);
        }

        @Override
        public boolean canStart() {
            return super.canStart() && IllagerEntity.this.m_68664768();
        }
    }
}

