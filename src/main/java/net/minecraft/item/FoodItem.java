package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_39394311;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class FoodItem extends Item {
    private final int hungerPoints;
    private final float saturation;
    private final boolean canBeCooked;
    private boolean alwaysEdible;
    private boolean large;
    private StatusEffectInstance effect;
    private float effectChance;

    public FoodItem(int i, float f, boolean bl, Item.Properties properties) {
        super(properties);
        this.hungerPoints = i;
        this.canBeCooked = bl;
        this.saturation = f;
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            playerEntity.getHungerManager().add(this, itemStack);
            world.playSound(
                null,
                playerEntity.x,
                playerEntity.y,
                playerEntity.z,
                SoundEvents.ENTITY_PLAYER_BURP,
                SoundCategory.PLAYERS,
                0.5F,
                world.random.nextFloat() * 0.1F + 0.9F
            );
            playerEntity.incrementStat(Stats.USED.get(this));
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.CONSUME_ITEM.run((ServerPlayerEntity)playerEntity, itemStack);
            }
        } else if (livingEntity instanceof C_39394311) {
            world.playSound(
                null,
                livingEntity.x,
                livingEntity.y,
                livingEntity.z,
                SoundEvents.ENTITY_FOX_EAT,
                SoundCategory.ANIMALS,
                1.0F,
                1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.4F
            );
        }

        this.addEatEffects(itemStack, world, livingEntity);
        itemStack.decrease(1);
        return itemStack;
    }

    protected void addEatEffects(ItemStack itemStack, World world, LivingEntity livingEntity) {
        if (!world.isClient && this.effect != null && world.random.nextFloat() < this.effectChance) {
            livingEntity.addStatusEffect(new StatusEffectInstance(this.effect));
        }
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return this.large ? 16 : 32;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.EAT;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (playerEntity.canEat(this.alwaysEdible)) {
            playerEntity.setHandInUse(interactionHand);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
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

    public FoodItem setStatusEffect(StatusEffectInstance statusEffectInstance, float f) {
        this.effect = statusEffectInstance;
        this.effectChance = f;
        return this;
    }

    public FoodItem setAlwaysEdible() {
        this.alwaysEdible = true;
        return this;
    }

    public FoodItem setLarge() {
        this.large = true;
        return this;
    }
}

