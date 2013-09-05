package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;

public enum FishItem__Type {
    COD(0, "cod", 2, 0.1F, 5, 0.6F),
    SALMON(1, "salmon", 2, 0.1F, 6, 0.8F),
    CLOWNFISH(2, "clownfish", 1, 0.1F),
    PUFFERFISH(3, "pufferfish", 1, 0.1F);

    private static final Map BY_ID = Maps.newHashMap();
    private final int id;
    private final String key;
    @Environment(EnvType.CLIENT)
    private Sprite spriteForRaw;
    @Environment(EnvType.CLIENT)
    private Sprite spriteForCooked;
    private final int hungerPointsForRaw;
    private final float saturationForRaw;
    private final int hungerPointsForCooked;
    private final float saturationForCooked;
    private boolean canBeCooked = false;

    FishItem__Type(int var3, String var4, int var5, float var6, int var7, float var8) {
        this.id = var3;
        this.key = var4;
        this.hungerPointsForRaw = var5;
        this.saturationForRaw = var6;
        this.hungerPointsForCooked = var7;
        this.saturationForCooked = var8;
        this.canBeCooked = true;
    }

    FishItem__Type(int var3, String var4, int var5, float var6) {
        this.id = var3;
        this.key = var4;
        this.hungerPointsForRaw = var5;
        this.saturationForRaw = var6;
        this.hungerPointsForCooked = 0;
        this.saturationForCooked = 0.0F;
        this.canBeCooked = false;
    }

    public int getId() {
        return this.id;
    }

    public String getKey() {
        return this.key;
    }

    public int getHungerPointsForRaw() {
        return this.hungerPointsForRaw;
    }

    public float getSaturationForRaw() {
        return this.saturationForRaw;
    }

    public int getHungerPointsForCooked() {
        return this.hungerPointsForCooked;
    }

    public float getSaturationForCooked() {
        return this.saturationForCooked;
    }

    @Environment(EnvType.CLIENT)
    public void loadSprites(SpriteRegistry var1) {
        this.spriteForRaw = var1.registerSprite("fish_" + this.key + "_raw");
        if (this.canBeCooked) {
            this.spriteForCooked = var1.registerSprite("fish_" + this.key + "_cooked");
        }
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSpriteForRaw() {
        return this.spriteForRaw;
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSpriteForCooked() {
        return this.spriteForCooked;
    }

    public boolean canBeCooked() {
        return this.canBeCooked;
    }

    public static FishItem__Type byId(int var0) {
        FishItem__Type var1 = (FishItem__Type)BY_ID.get(var0);
        return var1 == null ? COD : var1;
    }

    public static FishItem__Type byItem(ItemStack var0) {
        return var0.getItem() instanceof FishItem ? byId(var0.getMetadata()) : COD;
    }

    static {
        for (FishItem__Type var3 : values()) {
            BY_ID.put(var3.getId(), var3);
        }
    }
}

