package net.minecraft.entity.living.mob.monster;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;

public enum ZombieType {
    NORMAL("Zombie", false),
    VILLAGER_FARMER("Zombie", true),
    VILLAGER_LIBRARIAN("Zombie", true),
    VILLAGER_PRIEST("Zombie", true),
    VILLAGER_SMITH("Zombie", true),
    VILLAGER_BUTCHER("Zombie", true),
    HUSK("Husk", false);

    private boolean villager;
    private final TranslatableText name;

    ZombieType(String string, boolean bl) {
        this.villager = bl;
        this.name = new TranslatableText("entity." + string + ".name");
    }

    public int getId() {
        return this.ordinal();
    }

    public boolean isVillager() {
        return this.villager;
    }

    public int getProfession() {
        return this.villager ? this.getId() - 1 : 0;
    }

    public static ZombieType byId(int i) {
        return values()[i];
    }

    public static ZombieType byProfession(int i) {
        return i >= 0 && i < 5 ? byId(i + 1) : VILLAGER_FARMER;
    }

    public TranslatableText getName() {
        return this.name;
    }

    public boolean isSunSensitive() {
        return this != HUSK;
    }

    public SoundEvent getAmbientSound() {
        switch (this) {
            case HUSK:
                return SoundEvents.ENTITY_HUSK_AMBIENT;
            case VILLAGER_FARMER:
            case VILLAGER_LIBRARIAN:
            case VILLAGER_PRIEST:
            case VILLAGER_SMITH:
            case VILLAGER_BUTCHER:
                return SoundEvents.ENTITY_ZOMBIE_VILLAGER_AMBIENT;
            default:
                return SoundEvents.ENTITY_ZOMBIE_AMBIENT;
        }
    }

    public SoundEvent getHurtSound() {
        switch (this) {
            case HUSK:
                return SoundEvents.ENTITY_HUSK_HURT;
            case VILLAGER_FARMER:
            case VILLAGER_LIBRARIAN:
            case VILLAGER_PRIEST:
            case VILLAGER_SMITH:
            case VILLAGER_BUTCHER:
                return SoundEvents.ENTITY_ZOMBIE_VILLAGER_HURT;
            default:
                return SoundEvents.ENTITY_ZOMBIE_HURT;
        }
    }

    public SoundEvent getDeathSound() {
        switch (this) {
            case HUSK:
                return SoundEvents.ENTITY_HUSK_DEATH;
            case VILLAGER_FARMER:
            case VILLAGER_LIBRARIAN:
            case VILLAGER_PRIEST:
            case VILLAGER_SMITH:
            case VILLAGER_BUTCHER:
                return SoundEvents.ENTITY_ZOMBIE_VILLAGER_DEATH;
            default:
                return SoundEvents.ENTITY_ZOMBIE_DEATH;
        }
    }

    public SoundEvent getStepSound() {
        switch (this) {
            case HUSK:
                return SoundEvents.ENTITY_HUSK_STEP;
            case VILLAGER_FARMER:
            case VILLAGER_LIBRARIAN:
            case VILLAGER_PRIEST:
            case VILLAGER_SMITH:
            case VILLAGER_BUTCHER:
                return SoundEvents.ENTITY_ZOMBIE_VILLAGER_STEP;
            default:
                return SoundEvents.ENTITY_ZOMBIE_STEP;
        }
    }
}

