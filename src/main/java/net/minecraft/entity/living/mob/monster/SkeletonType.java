package net.minecraft.entity.living.mob.monster;

import net.minecraft.resource.Identifier;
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
}

