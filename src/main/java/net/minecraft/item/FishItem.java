package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class FishItem extends FoodItem {
    private final boolean cooked;

    public FishItem(boolean var1) {
        super(0, 0.0F, false);
        this.cooked = var1;
    }

    @Override
    public int getHungerPoints(ItemStack var1) {
        FishItem__Type var2 = FishItem__Type.byItem(var1);
        return this.cooked && var2.canBeCooked() ? var2.getHungerPointsForCooked() : var2.getHungerPointsForRaw();
    }

    @Override
    public float getSaturation(ItemStack var1) {
        FishItem__Type var2 = FishItem__Type.byItem(var1);
        return this.cooked && var2.canBeCooked() ? var2.getSaturationForCooked() : var2.getSaturationForRaw();
    }

    @Override
    public String asPotionIngredient(ItemStack var1) {
        return FishItem__Type.byItem(var1) == FishItem__Type.PUFFERFISH ? PotionHelper.PUFFERFISH : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (FishItem__Type var5 : FishItem__Type.values()) {
            var5.loadSprites(var1);
        }
    }

    @Override
    protected void addEatEffects(ItemStack var1, World var2, PlayerEntity var3) {
        FishItem__Type var4 = FishItem__Type.byItem(var1);
        if (var4 == FishItem__Type.PUFFERFISH) {
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.POISON.id, 1200, 3));
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.HUNGER.id, 300, 2));
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 300, 1));
        }

        super.addEatEffects(var1, var2, var3);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        FishItem__Type var2 = FishItem__Type.byItem(var1);
        return this.getTranslationKey() + "." + var2.getKey() + "." + (this.cooked && var2.canBeCooked() ? "cooked" : "raw");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        FishItem__Type var2 = FishItem__Type.byId(var1);
        return this.cooked && var2.canBeCooked() ? var2.getSpriteForCooked() : var2.getSpriteForRaw();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (FishItem__Type var7 : FishItem__Type.values()) {
            if (!this.cooked || var7.canBeCooked()) {
                var3.add(new ItemStack(this, 1, var7.getId()));
            }
        }
    }
}

