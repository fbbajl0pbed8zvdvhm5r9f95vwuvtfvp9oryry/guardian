package net.minecraft.entity.living.mob.monster.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.unmapped.C_53420757;
import net.minecraft.world.World;

public abstract class IllagerEntity extends C_53420757 {
    protected IllagerEntity(EntityType<? extends IllagerEntity> entityType, World world) {
        super(entityType, world);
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
        CROSSBOW_CHARGE;
    }
}

