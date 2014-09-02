package net.minecraft.world.level;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class LevelGeneratorType {
    public static final LevelGeneratorType[] TYPES = new LevelGeneratorType[16];
    public static final LevelGeneratorType DEFAULT = new LevelGeneratorType(0, "default", 1).setVersioned();
    public static final LevelGeneratorType FLAT = new LevelGeneratorType(1, "flat");
    public static final LevelGeneratorType LARGE_BIOMES = new LevelGeneratorType(2, "largeBiomes");
    public static final LevelGeneratorType AMPLIFIED = new LevelGeneratorType(3, "amplified").setHasInfo();
    public static final LevelGeneratorType CUSTOMIZED = new LevelGeneratorType(4, "customized");
    public static final LevelGeneratorType DEBUG = new LevelGeneratorType(5, "debug_all_block_states");
    public static final LevelGeneratorType DEFAULT_1_1 = new LevelGeneratorType(8, "default_1_1", 0).setVisible(false);
    private final int id;
    private final String name;
    private final int version;
    private boolean visible;
    private boolean versioned;
    private boolean info;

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

    @Environment(EnvType.CLIENT)
    public String getInfoTranslationKey() {
        return this.getTranslationKey() + ".info";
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
        for (int var1 = 0; var1 < TYPES.length; var1++) {
            if (TYPES[var1] != null && TYPES[var1].name.equalsIgnoreCase(var0)) {
                return TYPES[var1];
            }
        }

        return null;
    }

    public int getId() {
        return this.id;
    }

    private LevelGeneratorType setHasInfo() {
        this.info = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasInfo() {
        return this.info;
    }
}

