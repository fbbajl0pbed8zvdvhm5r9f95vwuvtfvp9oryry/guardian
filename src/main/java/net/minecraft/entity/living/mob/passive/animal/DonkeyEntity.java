package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class DonkeyEntity extends ChestedHorseEntity {
    public DonkeyEntity(World world) {
        super(EntityType.DONKEY, world);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        ChestedHorseEntity.registerSchema(dataFixerUpper, "donkey");
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.DONKEY;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        super.getAmbientSound();
        return SoundEvents.ENTITY_DONKEY_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        super.getDeathSound();
        return SoundEvents.ENTITY_DONKEY_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        super.getHurtSound(damageSource);
        return SoundEvents.ENTITY_DONKEY_HURT;
    }

    @Override
    public boolean canBreedWith(AnimalEntity animalEntity) {
        if (animalEntity == this) {
            return false;
        } else {
            return !(animalEntity instanceof DonkeyEntity) && !(animalEntity instanceof HorseEntity)
                ? false
                : this.canBreed() && ((HorseBaseEntity)animalEntity).canBreed();
        }
    }

    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        HorseBaseEntity horseBaseEntity = passiveEntity instanceof HorseEntity ? new MuleEntity(this.world) : new DonkeyEntity(this.world);
        this.setChildAttributes(passiveEntity, horseBaseEntity);
        return horseBaseEntity;
    }
}

