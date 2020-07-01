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
    private static final Map<RecipeBookType, Pair<String, String>> TAG_FIELDS;
    private final Map<RecipeBookType, TypeSettings> states;

    private RecipeBookSettings(Map<RecipeBookType, TypeSettings> map) {
        this.states = map;
    }

    public RecipeBookSettings() {
        this((Map)Util.make(Maps.newEnumMap(RecipeBookType.class), (enumMap) -> {
            RecipeBookType[] var1 = RecipeBookType.values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                RecipeBookType recipeBookType = var1[var3];
                enumMap.put(recipeBookType, new TypeSettings(false, false));
            }

        }));
    }

    @Environment(EnvType.CLIENT)
    public boolean isOpen(RecipeBookType recipeBookType) {
        return ((TypeSettings)this.states.get(recipeBookType)).open;
    }

    public void setOpen(RecipeBookType recipeBookType, boolean bl) {
        ((TypeSettings)this.states.get(recipeBookType)).open = bl;
    }

    public void setFiltering(RecipeBookType recipeBookType, boolean bl) {
        ((TypeSettings)this.states.get(recipeBookType)).filtering = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFiltering(RecipeBookType recipeBookType) {
        return ((TypeSettings)this.states.get(recipeBookType)).filtering;
    }

    public static RecipeBookSettings read(FriendlyByteBuf friendlyByteBuf) {
        Map<RecipeBookType, TypeSettings> map = Maps.newEnumMap(RecipeBookType.class);
        RecipeBookType[] var2 = RecipeBookType.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            RecipeBookType recipeBookType = var2[var4];
            boolean bl = friendlyByteBuf.readBoolean();
            boolean bl2 = friendlyByteBuf.readBoolean();
            map.put(recipeBookType, new TypeSettings(bl, bl2));
        }

        return new RecipeBookSettings(map);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        RecipeBookType[] var2 = RecipeBookType.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            RecipeBookType recipeBookType = var2[var4];
            TypeSettings typeSettings = (TypeSettings)this.states.get(recipeBookType);
            if (typeSettings == null) {
                friendlyByteBuf.writeBoolean(false);
                friendlyByteBuf.writeBoolean(false);
            } else {
                friendlyByteBuf.writeBoolean(typeSettings.open);
                friendlyByteBuf.writeBoolean(typeSettings.filtering);
            }
        }

    }

    public static RecipeBookSettings read(CompoundTag compoundTag) {
        Map<RecipeBookType, TypeSettings> map = Maps.newEnumMap(RecipeBookType.class);
        TAG_FIELDS.forEach((recipeBookType, pair) -> {
            boolean bl = compoundTag.getBoolean((String)pair.getFirst());
            boolean bl2 = compoundTag.getBoolean((String)pair.getSecond());
            map.put(recipeBookType, new TypeSettings(bl, bl2));
        });
        return new RecipeBookSettings(map);
    }

    public void write(CompoundTag compoundTag) {
        TAG_FIELDS.forEach((recipeBookType, pair) -> {
            TypeSettings typeSettings = (TypeSettings)this.states.get(recipeBookType);
            compoundTag.putBoolean((String)pair.getFirst(), typeSettings.open);
            compoundTag.putBoolean((String)pair.getSecond(), typeSettings.filtering);
        });
    }

    public RecipeBookSettings copy() {
        Map<RecipeBookType, TypeSettings> map = Maps.newEnumMap(RecipeBookType.class);
        RecipeBookType[] var2 = RecipeBookType.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            RecipeBookType recipeBookType = var2[var4];
            TypeSettings typeSettings = (TypeSettings)this.states.get(recipeBookType);
            map.put(recipeBookType, typeSettings.copy());
        }

        return new RecipeBookSettings(map);
    }

    public void replaceFrom(RecipeBookSettings recipeBookSettings) {
        this.states.clear();
        RecipeBookType[] var2 = RecipeBookType.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            RecipeBookType recipeBookType = var2[var4];
            TypeSettings typeSettings = (TypeSettings)recipeBookSettings.states.get(recipeBookType);
            this.states.put(recipeBookType, typeSettings.copy());
        }

    }

    public boolean equals(Object object) {
        return this == object || object instanceof RecipeBookSettings && this.states.equals(((RecipeBookSettings)object).states);
    }

    public int hashCode() {
        return this.states.hashCode();
    }

    static {
        TAG_FIELDS = ImmutableMap.of(RecipeBookType.CRAFTING, Pair.of("isGuiOpen", "isFilteringCraftable"), RecipeBookType.FURNACE, Pair.of("isFurnaceGuiOpen", "isFurnaceFilteringCraftable"), RecipeBookType.BLAST_FURNACE, Pair.of("isBlastingFurnaceGuiOpen", "isBlastingFurnaceFilteringCraftable"), RecipeBookType.SMOKER, Pair.of("isSmokerGuiOpen", "isSmokerFilteringCraftable"));
    }

    static final class TypeSettings {
        private boolean open;
        private boolean filtering;

        public TypeSettings(boolean bl, boolean bl2) {
            this.open = bl;
            this.filtering = bl2;
        }

        public TypeSettings copy() {
            return new TypeSettings(this.open, this.filtering);
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (!(object instanceof TypeSettings)) {
                return false;
            } else {
                TypeSettings typeSettings = (TypeSettings)object;
                return this.open == typeSettings.open && this.filtering == typeSettings.filtering;
            }
        }

        public int hashCode() {
            int i = this.open ? 1 : 0;
            i = 31 * i + (this.filtering ? 1 : 0);
            return i;
        }

        public String toString() {
            return "[open=" + this.open + ", filtering=" + this.filtering + ']';
        }
    }
}

