package net.minecraft.world.gen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class WorldGeneratorType {
    public static final WorldGeneratorType[] BY_ID = new WorldGeneratorType[16];
    public static final WorldGeneratorType DEFAULT = new WorldGeneratorType(0, "default", 1).setVersioned();
    public static final WorldGeneratorType FLAT = new WorldGeneratorType(1, "flat");
    public static final WorldGeneratorType LARGE_BIOMES = new WorldGeneratorType(2, "largeBiomes");
    public static final WorldGeneratorType AMPLIFIED = new WorldGeneratorType(3, "amplified").setHasInfo();
    public static final WorldGeneratorType CUSTOMIZED = new WorldGeneratorType(4, "customized");
    public static final WorldGeneratorType DEBUG_ALL_BLOCK_STATES = new WorldGeneratorType(5, "debug_all_block_states");
    public static final WorldGeneratorType DEFAULT_1_1 = new WorldGeneratorType(8, "default_1_1", 0).setVisible(false);
    private final int id;
    private final String key;
    private final int version;
    private boolean visible;
    private boolean versioned;
    private boolean info;

    private WorldGeneratorType(int var1, String var2) {
        this(var1, var2, 0);
    }

    private WorldGeneratorType(int var1, String var2, int var3) {
        this.key = var2;
        this.version = var3;
        this.visible = true;
        this.id = var1;
        BY_ID[var1] = this;
    }

    public String getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public String getTranslationKey() {
        return "generator." + this.key;
    }

    @Environment(EnvType.CLIENT)
    public String getInfoTranslationKey() {
        return this.getTranslationKey() + ".info";
    }

    public int getVersion() {
        return this.version;
    }

    public WorldGeneratorType getTypeForVersion(int var1) {
        return this == DEFAULT && var1 == 0 ? DEFAULT_1_1 : this;
    }

    private WorldGeneratorType setVisible(boolean var1) {
        this.visible = var1;
        return this;
    }

    private WorldGeneratorType setVersioned() {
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

    public static WorldGeneratorType byKey(String var0) {
        for (int var1 = 0; var1 < BY_ID.length; var1++) {
            if (BY_ID[var1] != null && BY_ID[var1].key.equalsIgnoreCase(var0)) {
                return BY_ID[var1];
            }
        }

        return null;
    }

    public int getId() {
        return this.id;
    }

    private WorldGeneratorType setHasInfo() {
        this.info = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasInfo() {
        return this.info;
    }
}

