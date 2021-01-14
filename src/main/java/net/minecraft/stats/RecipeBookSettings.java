package net.minecraft.stats;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.RecipeBookType;

public final class RecipeBookSettings {
    private static final Map<RecipeBookType, Pair<String, String>> TAG_FIELDS = ImmutableMap.of(
        RecipeBookType.CRAFTING,
        Pair.of("isGuiOpen", "isFilteringCraftable"),
        RecipeBookType.FURNACE,
        Pair.of("isFurnaceGuiOpen", "isFurnaceFilteringCraftable"),
        RecipeBookType.BLAST_FURNACE,
        Pair.of("isBlastingFurnaceGuiOpen", "isBlastingFurnaceFilteringCraftable"),
        RecipeBookType.SMOKER,
        Pair.of("isSmokerGuiOpen", "isSmokerFilteringCraftable")
    );
    private final Map<RecipeBookType, RecipeBookSettings.TypeSettings> states;

    private RecipeBookSettings(Map<RecipeBookType, RecipeBookSettings.TypeSettings> states) {
        this.states = states;
    }

    public RecipeBookSettings() {
        this(Util.make(Maps.newEnumMap(RecipeBookType.class), type -> {
            for (RecipeBookType recipeBookType : RecipeBookType.values()) {
                type.put(recipeBookType, new RecipeBookSettings.TypeSettings(false, false));
            }
        }));
    }

    @Environment(EnvType.CLIENT)
    public boolean isOpen(RecipeBookType type) {
        return this.states.get(type).open;
    }

    public void setOpen(RecipeBookType type, boolean isVisible) {
        this.states.get(type).open = isVisible;
    }

    public void setFiltering(RecipeBookType type, boolean shouldFilterCraftable) {
        this.states.get(type).filtering = shouldFilterCraftable;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFiltering(RecipeBookType type) {
        return this.states.get(type).filtering;
    }

    public static RecipeBookSettings read(FriendlyByteBuf buffer) {
        Map<RecipeBookType, RecipeBookSettings.TypeSettings> map = Maps.newEnumMap(RecipeBookType.class);

        for (RecipeBookType recipeBookType : RecipeBookType.values()) {
            boolean bl = buffer.readBoolean();
            boolean bl2 = buffer.readBoolean();
            map.put(recipeBookType, new RecipeBookSettings.TypeSettings(bl, bl2));
        }

        return new RecipeBookSettings(map);
    }

    public void write(FriendlyByteBuf buffer) {
        for (RecipeBookType recipeBookType : RecipeBookType.values()) {
            RecipeBookSettings.TypeSettings typeSettings = this.states.get(recipeBookType);
            if (typeSettings == null) {
                buffer.writeBoolean(false);
                buffer.writeBoolean(false);
            } else {
                buffer.writeBoolean(typeSettings.open);
                buffer.writeBoolean(typeSettings.filtering);
            }
        }
    }

    public static RecipeBookSettings read(CompoundTag tag) {
        Map<RecipeBookType, RecipeBookSettings.TypeSettings> map = Maps.newEnumMap(RecipeBookType.class);
        TAG_FIELDS.forEach((recipeBookType, pair) -> {
            boolean bl = tag.getBoolean(pair.getFirst());
            boolean bl2 = tag.getBoolean(pair.getSecond());
            map.put(recipeBookType, new RecipeBookSettings.TypeSettings(bl, bl2));
        });
        return new RecipeBookSettings(map);
    }

    public void write(CompoundTag tag) {
        TAG_FIELDS.forEach((recipeBookType, pair) -> {
            RecipeBookSettings.TypeSettings typeSettings = this.states.get(recipeBookType);
            tag.putBoolean(pair.getFirst(), typeSettings.open);
            tag.putBoolean(pair.getSecond(), typeSettings.filtering);
        });
    }

    public RecipeBookSettings copy() {
        Map<RecipeBookType, RecipeBookSettings.TypeSettings> map = Maps.newEnumMap(RecipeBookType.class);

        for (RecipeBookType recipeBookType : RecipeBookType.values()) {
            RecipeBookSettings.TypeSettings typeSettings = this.states.get(recipeBookType);
            map.put(recipeBookType, typeSettings.copy());
        }

        return new RecipeBookSettings(map);
    }

    public void replaceFrom(RecipeBookSettings recipeBookSettings) {
        this.states.clear();

        for (RecipeBookType recipeBookType : RecipeBookType.values()) {
            RecipeBookSettings.TypeSettings typeSettings = recipeBookSettings.states.get(recipeBookType);
            this.states.put(recipeBookType, typeSettings.copy());
        }
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof RecipeBookSettings && this.states.equals(((RecipeBookSettings)object).states);
    }

    @Override
    public int hashCode() {
        return this.states.hashCode();
    }

    static final class TypeSettings {
        private boolean open;
        private boolean filtering;

        public TypeSettings(boolean bl, boolean bl2) {
            this.open = bl;
            this.filtering = bl2;
        }

        public RecipeBookSettings.TypeSettings copy() {
            return new RecipeBookSettings.TypeSettings(this.open, this.filtering);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof RecipeBookSettings.TypeSettings)) {
                return false;
            }

            RecipeBookSettings.TypeSettings typeSettings = (RecipeBookSettings.TypeSettings)object;
            return this.open == typeSettings.open && this.filtering == typeSettings.filtering;
        }

        @Override
        public int hashCode() {
            int i = this.open ? 1 : 0;
            return 31 * i + (this.filtering ? 1 : 0);
        }

        @Override
        public String toString() {
            return "[open=" + this.open + ", filtering=" + this.filtering + ']';
        }
    }
}

