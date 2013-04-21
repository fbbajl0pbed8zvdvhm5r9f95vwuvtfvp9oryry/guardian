package net.minecraft.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class FoodItem extends Item {
    public final int eatingTime = 32;
    private final int hungerPoints;
    private final float saturation;
    private final boolean canBeCooked;
    private boolean alwaysEdible;
    private int effect;
    private int duration;
    private int multiplier;
    private float effectChance;

    public FoodItem(int var1, int var2, float var3, boolean var4) {
        super(var1);
        this.hungerPoints = var2;
        this.canBeCooked = var4;
        this.saturation = var3;
        this.setCreativeModeTab(CreativeModeTab.FOOD);
    }

    public FoodItem(int var1, int var2, boolean var3) {
        this(var1, var2, 0.6F, var3);
    }

    @Override
    public ItemStack finishUsing(ItemStack var1, World var2, PlayerEntity var3) {
        var1.size--;
        var3.getHungerManager().add(this);
        var2.playSound((Entity)var3, "random.burp", 0.5F, var2.random.nextFloat() * 0.1F + 0.9F);
        this.addEatEffects(var1, var2, var3);
        return var1;
    }

    protected void addEatEffects(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var2.isMultiplayer && this.effect > 0 && var2.random.nextFloat() < this.effectChance) {
            var3.addStatusEffect(new StatusEffectInstance(this.effect, this.duration * 20, this.multiplier));
        }
    }

    @Override
    public int getUseDuration(ItemStack var1) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.EAT;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.canEat(this.alwaysEdible)) {
            var3.setItemInUse(var1, this.getUseDuration(var1));
        }

        return var1;
    }

    public int getHungerPoints() {
        return this.hungerPoints;
    }

    public float getSaturation() {
        return this.saturation;
    }

    public boolean canBeCooked() {
        return this.canBeCooked;
    }

    public FoodItem setStatusEffect(int var1, int var2, int var3, float var4) {
        this.effect = var1;
        this.duration = var2;
        this.multiplier = var3;
        this.effectChance = var4;
        return this;
    }

    public FoodItem setAlwaysEdible() {
        this.alwaysEdible = true;
        return this;
    }
}

