package net.minecraft.world.gen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class WorldGeneratorType {
    public static final WorldGeneratorType[] BY_ID = new WorldGeneratorType[16];
    public static final WorldGeneratorType DEFAULT = new WorldGeneratorType(0, "default", 1).setVersioned();
    public static final WorldGeneratorType FLAT = new WorldGeneratorType(1, "flat");
    public static final WorldGeneratorType LARGE_BIOMES = new WorldGeneratorType(2, "largeBiomes");
    public static final WorldGeneratorType AMPLIFIED = new WorldGeneratorType(3, "amplified").setHasInfo();
    public static final WorldGeneratorType CUSTOMIZED = new WorldGeneratorType(4, "customized").setVisible(false);
    public static final WorldGeneratorType DEBUG_ALL_BLOCK_STATES = new WorldGeneratorType(5, "debug_all_block_states");
    public static final WorldGeneratorType DEFAULT_1_1 = new WorldGeneratorType(8, "default_1_1", 0).setVisible(false);
    private final int id;
    private final String key;
    private final int version;
    private boolean visible;
    private boolean versioned;
    private boolean info;

    private WorldGeneratorType(int i, String string) {
        this(i, string, 0);
    }

    private WorldGeneratorType(int i, String string, int j) {
        this.key = string;
        this.version = j;
        this.visible = true;
        this.id = i;
        BY_ID[i] = this;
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

    public WorldGeneratorType getTypeForVersion(int i) {
        return this == DEFAULT && i == 0 ? DEFAULT_1_1 : this;
    }

    private WorldGeneratorType setVisible(boolean bl) {
        this.visible = bl;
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

    public static WorldGeneratorType byKey(String string) {
        for (WorldGeneratorType worldGeneratorType : BY_ID) {
            if (worldGeneratorType != null && worldGeneratorType.key.equalsIgnoreCase(string)) {
                return worldGeneratorType;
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

