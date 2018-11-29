package net.minecraft.world.gen;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class WorldGeneratorType {
    public static final WorldGeneratorType[] BY_ID = new WorldGeneratorType[16];
    public static final WorldGeneratorType DEFAULT = new WorldGeneratorType(0, "default", 1).setVersioned();
    public static final WorldGeneratorType FLAT = new WorldGeneratorType(1, "flat").setCustomizable(true);
    public static final WorldGeneratorType LARGE_BIOMES = new WorldGeneratorType(2, "largeBiomes");
    public static final WorldGeneratorType AMPLIFIED = new WorldGeneratorType(3, "amplified").setHasInfo();
    public static final WorldGeneratorType CUSTOMIZED = new WorldGeneratorType(4, "customized", "normal", 0).setCustomizable(true).setVisible(false);
    public static final WorldGeneratorType BUFFET = new WorldGeneratorType(5, "buffet").setCustomizable(true);
    public static final WorldGeneratorType DEBUG_ALL_BLOCK_STATES = new WorldGeneratorType(6, "debug_all_block_states");
    public static final WorldGeneratorType DEFAULT_1_1 = new WorldGeneratorType(8, "default_1_1", 0).setVisible(false);
    private final int id;
    private final String key;
    private final String name;
    private final int version;
    private boolean visible;
    private boolean versioned;
    private boolean info;
    private boolean customizable;

    private WorldGeneratorType(int i, String string) {
        this(i, string, string, 0);
    }

    private WorldGeneratorType(int i, String string, int j) {
        this(i, string, string, j);
    }

    private WorldGeneratorType(int i, String string, String string2, int j) {
        this.key = string;
        this.name = string2;
        this.version = j;
        this.visible = true;
        this.id = i;
        BY_ID[i] = this;
    }

    public String getKey() {
        return this.key;
    }

    public String getName() {
        return this.name;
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

    @Environment(EnvType.CLIENT)
    public boolean isCustomizable() {
        return this.customizable;
    }

    public WorldGeneratorType setCustomizable(boolean bl) {
        this.customizable = bl;
        return this;
    }

    private WorldGeneratorType setVisible(boolean bl) {
        this.visible = bl;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isVisible() {
        return this.visible;
    }

    private WorldGeneratorType setVersioned() {
        this.versioned = true;
        return this;
    }

    public boolean isVersioned() {
        return this.versioned;
    }

    @Nullable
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

    @Environment(EnvType.CLIENT)
    public boolean hasInfo() {
        return this.info;
    }

    private WorldGeneratorType setHasInfo() {
        this.info = true;
        return this;
    }
}

