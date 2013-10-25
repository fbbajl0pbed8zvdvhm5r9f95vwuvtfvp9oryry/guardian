package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.FishItem;
import net.minecraft.item.ItemStack;

public enum FishType {
    COD(0, "cod", 2, 0.1F, 5, 0.6F),
    SALMON(1, "salmon", 2, 0.1F, 6, 0.8F),
    CLOWNFISH(2, "clownfish", 1, 0.1F),
    PUFFERFISH(3, "pufferfish", 1, 0.1F);

    private static final Map TYPES = Maps.newHashMap();
    private final int meta;
    private final String name;
    @Environment(EnvType.CLIENT)
    private Texture field_6965;
    @Environment(EnvType.CLIENT)
    private Texture field_6966;
    private final int field_6967;
    private final float field_6968;
    private final int field_6969;
    private final float field_6970;
    private boolean field_6971 = false;

    FishType(int var3, String var4, int var5, float var6, int var7, float var8) {
        this.meta = var3;
        this.name = var4;
        this.field_6967 = var5;
        this.field_6968 = var6;
        this.field_6969 = var7;
        this.field_6970 = var8;
        this.field_6971 = true;
    }

    FishType(int var3, String var4, int var5, float var6) {
        this.meta = var3;
        this.name = var4;
        this.field_6967 = var5;
        this.field_6968 = var6;
        this.field_6969 = 0;
        this.field_6970 = 0.0F;
        this.field_6971 = false;
    }

    public int getMeta() {
        return this.meta;
    }

    public String getName() {
        return this.name;
    }

    public int method_6353() {
        return this.field_6967;
    }

    public float method_6354() {
        return this.field_6968;
    }

    public int method_6355() {
        return this.field_6969;
    }

    public float method_6356() {
        return this.field_6970;
    }

    @Environment(EnvType.CLIENT)
    public void method_6351(TextureRegistry var1) {
        this.field_6965 = var1.registerTexture("fish_" + this.name + "_raw");
        if (this.field_6971) {
            this.field_6966 = var1.registerTexture("fish_" + this.name + "_cooked");
        }
    }

    @Environment(EnvType.CLIENT)
    public Texture method_6357() {
        return this.field_6965;
    }

    @Environment(EnvType.CLIENT)
    public Texture method_6358() {
        return this.field_6966;
    }

    public boolean method_6359() {
        return this.field_6971;
    }

    public static FishType get(int var0) {
        FishType var1 = (FishType)TYPES.get(var0);
        return var1 == null ? COD : var1;
    }

    public static FishType get(ItemStack var0) {
        return var0.getItem() instanceof FishItem ? get(var0.getData()) : COD;
    }

    static {
        for (FishType var3 : values()) {
            TYPES.put(var3.getMeta(), var3);
        }
    }
}

