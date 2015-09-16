package net.minecraft.entity.living.mob.passive.animal;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.text.TranslatableText;

public enum HorseType {
    HORSE("horse", "horse_white", "mob.horse.idle", "mob.horse.hit", "mob.horse.death"),
    DONKEY("donkey", "mule", "mob.horse.donkey.idle", "mob.horse.donkey.hit", "mob.horse.donkey.death"),
    MULE("mule", "donkey", "mob.horse.donkey.idle", "mob.horse.donkey.hit", "mob.horse.donkey.death"),
    ZOMBIE("zombiehorse", "horse_zombie", "mob.horse.zombie.idle", "mob.horse.zombie.hit", "mob.horse.zombie.death"),
    SKELETON("skeletonhorse", "horse_skeleton", "mob.horse.skeleton.idle", "mob.horse.skeleton.hit", "mob.horse.skeleton.death");

    private final TranslatableText name;
    private final Identifier texture;
    private final String hurt;
    private final String ambient;
    private final String death;

    HorseType(String string, String string2, String string3, String string4, String string5) {
        this.name = new TranslatableText("entity." + string + ".name");
        this.texture = new Identifier("textures/entity/horse/" + string2 + ".png");
        this.hurt = string4;
        this.ambient = string3;
        this.death = string5;
    }

    public String getAmbientSound() {
        return this.ambient;
    }

    public String getHurtSound() {
        return this.hurt;
    }

    public String getDeathSound() {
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
}

