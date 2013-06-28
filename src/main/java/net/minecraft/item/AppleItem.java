package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.Rarity;
import net.minecraft.world.World;

public class AppleItem extends FoodItem {
    public AppleItem(int var1, int var2, float var3, boolean var4) {
        super(var1, var2, var3, var4);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return var1.getData() > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Rarity getRarity(ItemStack var1) {
        return var1.getData() == 0 ? Rarity.RARE : Rarity.EPIC;
    }

    @Override
    protected void eat(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var2.isClient) {
            var3.addStatusEffect(new StatusEffectInstance(StatusEffect.ABSORPTION.id, 2400, 0));
        }

        if (var1.getData() > 0) {
            if (!var2.isClient) {
                var3.addStatusEffect(new StatusEffectInstance(StatusEffect.REGENERATION.id, 600, 4));
                var3.addStatusEffect(new StatusEffectInstance(StatusEffect.RESISTANCE.id, 6000, 0));
                var3.addStatusEffect(new StatusEffectInstance(StatusEffect.FIRE_RESISTANCE.id, 6000, 0));
            }
        } else {
            super.eat(var1, var2, var3);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }
}

