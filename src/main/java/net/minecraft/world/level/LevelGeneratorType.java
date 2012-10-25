package net.minecraft.world.level;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class LevelGeneratorType {
    public static final LevelGeneratorType[] TYPES = new LevelGeneratorType[16];
    public static final LevelGeneratorType DEFAULT = new LevelGeneratorType(0, "default", 1).setVersioned();
    public static final LevelGeneratorType FLAT = new LevelGeneratorType(1, "flat");
    public static final LevelGeneratorType LARGE_BIOMES = new LevelGeneratorType(2, "largeBiomes");
    public static final LevelGeneratorType DEFAULT_1_1 = new LevelGeneratorType(8, "default_1_1", 0).setVisible(false);
    private final int id;
    private final String name;
    private final int version;
    private boolean visible;
    private boolean versioned;

    private LevelGeneratorType(int var1, String var2) {
        this(var1, var2, 0);
    }

    private LevelGeneratorType(int var1, String var2, int var3) {
        this.name = var2;
        this.version = var3;
        this.visible = true;
        this.id = var1;
        TYPES[var1] = this;
    }

    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public String getTranslationKey() {
        return "generator." + this.name;
    }

    public int getVersion() {
        return this.version;
    }

    public LevelGeneratorType getTypeForVersion(int var1) {
        return this == DEFAULT && var1 == 0 ? DEFAULT_1_1 : this;
    }

    private LevelGeneratorType setVisible(boolean var1) {
        this.visible = var1;
        return this;
    }

    private LevelGeneratorType setVersioned() {
        this.versioned = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isVisible() {
        return this.visible;
    }

    public boolean isVersioned() {
        return this.versioned;
    }

    public static LevelGeneratorType getTypeFromName(String var0) {
        for (LevelGeneratorType var4 : TYPES) {
            if (var4 != null && var4.name.equalsIgnoreCase(var0)) {
                return var4;
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

