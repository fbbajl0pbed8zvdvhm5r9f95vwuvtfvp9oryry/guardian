package net.minecraft.entity.living.mob.monster.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.world.World;

public abstract class IllagerEntity extends MonsterEntity {
    protected static final DataAttribute<Byte> AGGRESSIVE = SyncedData.registerSerializer(IllagerEntity.class, DataSerializers.BYTE);

    protected IllagerEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(AGGRESSIVE, (byte)0);
    }

    @Environment(EnvType.CLIENT)
    protected boolean isAggressive(int i) {
        int j = this.syncedData.get(AGGRESSIVE);
        return (j & i) != 0;
    }

    protected void setAggressive(int i, boolean bl) {
        int j = this.syncedData.get(AGGRESSIVE);
        if (bl) {
            j |= i;
        } else {
            j &= ~i;
        }

        this.syncedData.set(AGGRESSIVE, (byte)(j & 0xFF));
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

