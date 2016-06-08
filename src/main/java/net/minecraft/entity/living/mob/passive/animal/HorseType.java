package net.minecraft.entity.living.mob.passive.animal;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public enum HorseType {
    HORSE(
        "EntityHorse", "horse_white", SoundEvents.ENTITY_HORSE_AMBIENT, SoundEvents.ENTITY_HORSE_HURT, SoundEvents.ENTITY_HORSE_DEATH, BuiltInLootTables.HORSE
    ),
    DONKEY("Donkey", "donkey", SoundEvents.ENTITY_DONKEY_AMBIENT, SoundEvents.ENTITY_DONKEY_HURT, SoundEvents.ENTITY_DONKEY_DEATH, BuiltInLootTables.HORSE),
    MULE("Mule", "mule", SoundEvents.ENTITY_MULE_AMBIENT, SoundEvents.ENTITY_MULE_HURT, SoundEvents.ENTITY_MULE_DEATH, BuiltInLootTables.HORSE),
    ZOMBIE(
        "ZombieHorse",
        "horse_zombie",
        SoundEvents.ENTITY_ZOMBIE_HORSE_AMBIENT,
        SoundEvents.ENTITY_ZOMBIE_HORSE_HURT,
        SoundEvents.ENTITY_ZOMBIE_HORSE_DEATH,
        BuiltInLootTables.ZOMBIE_HORSE
    ),
    SKELETON(
        "SkeletonHorse",
        "horse_skeleton",
        SoundEvents.ENTITY_SKELETON_HORSE_AMBIENT,
        SoundEvents.ENTITY_SKELETON_HORSE_HURT,
        SoundEvents.ENTITY_SKELETON_HORSE_DEATH,
        BuiltInLootTables.SKELETON_HORSE
    );

    private final TranslatableText name;
    private final Identifier texture;
    private final SoundEvent hurt;
    private final SoundEvent ambient;
    private final SoundEvent death;
    private final Identifier loot;

    HorseType(String string, String string2, SoundEvent soundEvent, SoundEvent soundEvent2, SoundEvent soundEvent3, Identifier identifier) {
        this.name = new TranslatableText("entity." + string + ".name");
        this.texture = new Identifier("textures/entity/horse/" + string2 + ".png");
        this.hurt = soundEvent2;
        this.ambient = soundEvent;
        this.death = soundEvent3;
        this.loot = identifier;
    }

    public SoundEvent getAmbientSound() {
        return this.ambient;
    }

    public SoundEvent getHurtSound() {
        return this.hurt;
    }

    public SoundEvent getDeathSound() {
        return this.death;
    }

    public TranslatableText getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public Identifier getTexture() {
        return this.texture;
    }

    public boolean hasChest() {
        return this == DONKEY || this == MULE;
    }

    public boolean isVehicle() {
        return this == DONKEY || this == MULE;
    }

    public boolean isUndead() {
        return this == ZOMBIE || this == SKELETON;
    }

    public boolean canBreed() {
        return !this.isUndead() && this != MULE;
    }

    public boolean setHasChest() {
        return this == HORSE;
    }

    public int getId() {
        return this.ordinal();
    }

    public static HorseType byId(int i) {
        return values()[i];
    }

    public Identifier getLootTable() {
        return this.loot;
    }
}

