package net.minecraft.entity.living.mob.monster;

import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public enum SkeletonType {
    NORMAL("Skeleton", BuiltInLootTables.SKELETON),
    WITHER("WitherSkeleton", BuiltInLootTables.WITHER_SKELETON),
    STRAY("Stray", BuiltInLootTables.STRAY);

    private final TranslatableText name;
    private final Identifier loot;

    SkeletonType(String string, Identifier identifier) {
        this.name = new TranslatableText("entity." + string + ".name");
        this.loot = identifier;
    }

    public int getId() {
        return this.ordinal();
    }

    public static SkeletonType byId(int i) {
        return values()[i];
    }

    public Identifier getLootTable() {
        return this.loot;
    }

    public SoundEvent getAmbientSound() {
        switch (this) {
            case WITHER:
                return SoundEvents.ENTITY_WITHER_SKELETON_AMBIENT;
            case STRAY:
                return SoundEvents.ENTITY_STRAY_AMBIENT;
            default:
                return SoundEvents.ENTITY_SKELETON_AMBIENT;
        }
    }

    public SoundEvent getHurtSound() {
        switch (this) {
            case WITHER:
                return SoundEvents.ENTITY_WITHER_SKELETON_HURT;
            case STRAY:
                return SoundEvents.ENTITY_STRAY_HURT;
            default:
                return SoundEvents.ENTITY_SKELETON_HURT;
        }
    }

    public SoundEvent getDeathSound() {
        switch (this) {
            case WITHER:
                return SoundEvents.ENTITY_WITHER_SKELETON_DEATH;
            case STRAY:
                return SoundEvents.ENTITY_STRAY_DEATH;
            default:
                return SoundEvents.ENTITY_SKELETON_DEATH;
        }
    }

    public SoundEvent getStepSound() {
        switch (this) {
            case WITHER:
                return SoundEvents.ENTITY_WITHER_SKELETON_STEP;
            case STRAY:
                return SoundEvents.ENTITY_STRAY_STEP;
            default:
                return SoundEvents.ENTITY_SKELETON_STEP;
        }
    }
}

