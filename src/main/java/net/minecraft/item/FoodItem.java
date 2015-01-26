package net.minecraft.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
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

    public FoodItem(int i, float f, boolean bl) {
        this.hungerPoints = i;
        this.canBeCooked = bl;
        this.saturation = f;
        this.setCreativeModeTab(CreativeModeTab.FOOD);
    }

    public FoodItem(int i, boolean bl) {
        this(i, 0.6F, bl);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        itemStack.size--;
        playerEntity.getHungerManager().add(this, itemStack);
        world.playSound((Entity)playerEntity, "random.burp", 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
        this.addEatEffects(itemStack, world, playerEntity);
        playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return itemStack;
    }

    protected void addEatEffects(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!world.isClient && this.effect > 0 && world.random.nextFloat() < this.effectChance) {
            playerEntity.addStatusEffect(new StatusEffectInstance(this.effect, this.duration * 20, this.multiplier));
        }
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.EAT;
    }

    @Override
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (playerEntity.canEat(this.alwaysEdible)) {
            playerEntity.setItemInUse(itemStack, this.getUseDuration(itemStack));
        }

        return itemStack;
    }

    public int getHungerPoints(ItemStack itemStack) {
        return this.hungerPoints;
    }

    public float getSaturation(ItemStack itemStack) {
        return this.saturation;
    }

    public boolean canBeCooked() {
        return this.canBeCooked;
    }

    public FoodItem setStatusEffect(int i, int j, int k, float f) {
        this.effect = i;
        this.duration = j;
        this.multiplier = k;
        this.effectChance = f;
        return this;
    }

    public FoodItem setAlwaysEdible() {
        this.alwaysEdible = true;
        return this;
    }
}

