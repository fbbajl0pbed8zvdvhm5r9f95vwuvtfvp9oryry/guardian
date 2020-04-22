package net.minecraft.world.level;

import com.mojang.datafixers.Dynamic;
import java.util.function.BiFunction;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.level.levelgen.ChunkGeneratorProvider;

public class LevelType {
    public static final LevelType[] LEVEL_TYPES = new LevelType[16];
    private static final Dynamic<?> EMPTY_SETTINGS;
    public static final LevelType NORMAL;
    public static final LevelType FLAT;
    public static final LevelType LARGE_BIOMES;
    public static final LevelType AMPLIFIED;
    public static final LevelType CUSTOMIZED;
    public static final LevelType BUFFET;
    public static final LevelType DEBUG_ALL_BLOCK_STATES;
    public static final LevelType NORMAL_1_1;
    private final int id;
    private final String generatorName;
    private final String generatorSerialization;
    private final int version;
    private final Function<Dynamic<?>, ChunkGeneratorProvider> provider;
    private final LazyLoadedValue<ChunkGeneratorProvider> defaultProvider;
    private boolean selectable;
    private boolean replacement;
    private final Component description;
    private boolean hasHelpText;
    private final Component helpText;
    private boolean hasCustomOptions;

    private LevelType(int i, String string, BiFunction<LevelType, Dynamic<?>, ChunkGeneratorProvider> biFunction) {
        this(i, string, string, 0, biFunction);
    }

    private LevelType(int i, String string, int j, BiFunction<LevelType, Dynamic<?>, ChunkGeneratorProvider> biFunction) {
        this(i, string, string, j, biFunction);
    }

    private LevelType(int i, String string, String string2, int j, BiFunction<LevelType, Dynamic<?>, ChunkGeneratorProvider> biFunction) {
        this.generatorName = string;
        this.generatorSerialization = string2;
        this.version = j;
        this.provider = (dynamic) -> {
            return (ChunkGeneratorProvider)biFunction.apply(this, dynamic);
        };
        this.defaultProvider = new LazyLoadedValue(() -> {
            return (ChunkGeneratorProvider)biFunction.apply(this, EMPTY_SETTINGS);
        });
        this.selectable = true;
        this.id = i;
        LEVEL_TYPES[i] = this;
        this.description = new TranslatableComponent("generator." + string);
        this.helpText = new TranslatableComponent("generator." + string + ".info");
    }

    public String getName() {
        return this.generatorName;
    }

    public String getSerialization() {
        return this.generatorSerialization;
    }

    @Environment(EnvType.CLIENT)
    public Component getDescription() {
        return this.description;
    }

    @Environment(EnvType.CLIENT)
    public Component getHelpText() {
        return this.helpText;
    }

    public int getVersion() {
        return this.version;
    }

    public LevelType getReplacementForVersion(int i) {
        return this == NORMAL && i == 0 ? NORMAL_1_1 : this;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasCustomOptions() {
        return this.hasCustomOptions;
    }

    public LevelType setCustomOptions(boolean bl) {
        this.hasCustomOptions = bl;
        return this;
    }

    private LevelType setSelectableByUser(boolean bl) {
        this.selectable = bl;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean isSelectable() {
        return this.selectable;
    }

    private LevelType setHasReplacement() {
        this.replacement = true;
        return this;
    }

    public boolean hasReplacement() {
        return this.replacement;
    }

    @Nullable
    public static LevelType getLevelType(String string) {
        LevelType[] var1 = LEVEL_TYPES;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            LevelType levelType = var1[var3];
            if (levelType != null && levelType.generatorName.equalsIgnoreCase(string)) {
                return levelType;
            }
        }

        return null;
    }

    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasHelpText() {
        return this.hasHelpText;
    }

    private LevelType setHasHelpText() {
        this.hasHelpText = true;
        return this;
    }

    public ChunkGeneratorProvider createProvider(Dynamic<?> dynamic) {
        return (ChunkGeneratorProvider)this.provider.apply(dynamic);
    }

    public ChunkGeneratorProvider getDefaultProvider() {
        return (ChunkGeneratorProvider)this.defaultProvider.get();
    }

    static {
        EMPTY_SETTINGS = new Dynamic(NbtOps.INSTANCE, new CompoundTag());
        NORMAL = (new LevelType(0, "default", 1, ChunkGeneratorProvider::createNormal)).setHasReplacement();
        FLAT = (new LevelType(1, "flat", ChunkGeneratorProvider::createFlat)).setCustomOptions(true);
        LARGE_BIOMES = new LevelType(2, "largeBiomes", ChunkGeneratorProvider::createNormal);
        AMPLIFIED = (new LevelType(3, "amplified", ChunkGeneratorProvider::createNormal)).setHasHelpText();
        CUSTOMIZED = (new LevelType(4, "customized", "normal", 0, ChunkGeneratorProvider::createNormal)).setCustomOptions(true).setSelectableByUser(false);
        BUFFET = (new LevelType(5, "buffet", ChunkGeneratorProvider::createBuffet)).setCustomOptions(true);
        DEBUG_ALL_BLOCK_STATES = new LevelType(6, "debug_all_block_states", ChunkGeneratorProvider::createDebug);
        NORMAL_1_1 = (new LevelType(8, "default_1_1", 0, ChunkGeneratorProvider::createNormal)).setSelectableByUser(false);
    }
}

