package net.minecraft.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class FoodItem extends Item {
    public final int eatingTime = 32;
    private final int hungerPoints;
    private final float saturation;
    private final boolean meat;
    private boolean alwaysEdible;
    private int statusEffectId;
    private int duration;
    private int multiplier;
    private float effectChance;

    public FoodItem(int var1, float var2, boolean var3) {
        this.hungerPoints = var1;
        this.meat = var3;
        this.saturation = var2;
        this.setItemGroup(ItemGroup.FOOD);
    }

    public FoodItem(int var1, boolean var2) {
        this(var1, 0.6F, var2);
    }

    @Override
    public ItemStack onFinishUse(ItemStack var1, World var2, PlayerEntity var3) {
        var1.count--;
        var3.getHungerManager().incrementStat(this, var1);
        var2.playSound((Entity)var3, "random.burp", 0.5F, var2.random.nextFloat() * 0.1F + 0.9F);
        this.eat(var1, var2, var3);
        var3.incrementStat(Stats.USED[Item.getRawId(this)]);
        return var1;
    }

    protected void eat(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var2.isClient && this.statusEffectId > 0 && var2.random.nextFloat() < this.effectChance) {
            var3.addStatusEffect(new StatusEffectInstance(this.statusEffectId, this.duration * 20, this.multiplier));
        }
    }

    @Override
    public int getMaxUseTime(ItemStack var1) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.EAT;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.canConsume(this.alwaysEdible)) {
            var3.setUseItem(var1, this.getMaxUseTime(var1));
        }

        return var1;
    }

    public int getHungerPoints(ItemStack var1) {
        return this.hungerPoints;
    }

    public float getSaturation(ItemStack var1) {
        return this.saturation;
    }

    public boolean isMeat() {
        return this.meat;
    }

    public FoodItem setStatusEffect(int var1, int var2, int var3, float var4) {
        this.statusEffectId = var1;
        this.duration = var2;
        this.multiplier = var3;
        this.effectChance = var4;
        return this;
    }

    public FoodItem alwaysEdible() {
        this.alwaysEdible = true;
        return this;
    }
}

