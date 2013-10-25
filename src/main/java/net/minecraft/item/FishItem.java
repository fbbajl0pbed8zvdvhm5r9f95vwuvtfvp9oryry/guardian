package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectStrings;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.FishType;
import net.minecraft.world.World;

public class FishItem extends FoodItem {
    private final boolean cooked;

    public FishItem(boolean var1) {
        super(0, 0.0F, false);
        this.cooked = var1;
    }

    @Override
    public int getHungerPoints(ItemStack var1) {
        FishType var2 = FishType.get(var1);
        return this.cooked && var2.method_6359() ? var2.method_6355() : var2.method_6353();
    }

    @Override
    public float getSaturation(ItemStack var1) {
        FishType var2 = FishType.get(var1);
        return this.cooked && var2.method_6359() ? var2.method_6356() : var2.method_6354();
    }

    @Override
    public String getStatusEffectString(ItemStack var1) {
        return FishType.get(var1) == FishType.PUFFERFISH ? StatusEffectStrings.WATER_BREATHING : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        for (FishType var5 : FishType.values()) {
            var5.method_6351(var1);
        }
    }

    @Override
    protected void eat(ItemStack var1, World var2, PlayerEntity var3) {
        FishType var4 = FishType.get(var1);
        if (var4 == FishType.PUFFERFISH) {
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.POISON.id, 1200, 3));
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.HUNGER.id, 300, 2));
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 300, 1));
        }

        super.eat(var1, var2, var3);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        FishType var2 = FishType.get(var1);
        return this.getTranslationKey() + "." + var2.getName() + "." + (this.cooked && var2.method_6359() ? "cooked" : "raw");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        FishType var2 = FishType.get(var1);
        return this.cooked && var2.method_6359() ? var2.method_6358() : var2.method_6357();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (FishType var7 : FishType.values()) {
            if (!this.cooked || var7.method_6359()) {
                var3.add(new ItemStack(this, 1, var7.getMeta()));
            }
        }
    }
}

