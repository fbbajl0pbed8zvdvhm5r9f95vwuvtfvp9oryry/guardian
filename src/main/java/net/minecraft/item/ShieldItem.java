package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ShieldItem extends Item {
    public ShieldItem() {
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
        this.setMaxDamage(336);
        this.addProperty(new Identifier("blocking"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getItemInUse() == itemStack ? 1.0F : 0.0F;
            }
        });
        DispenserBlock.BEHAVIORS.put(this, ArmorItem.DISPENSE_BEHAVIOR);
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return itemStack.getNbt("BlockEntityTag") != null
            ? this.getTranslationKey() + '.' + getBaseColor(itemStack).getKey()
            : super.getTranslationKey(itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        BannerItem.addHoverText(itemStack, list);
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return Ingredient.of(Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS, Blocks.JUNGLE_PLANKS, Blocks.ACACIA_PLANKS, Blocks.DARK_OAK_PLANKS)
                .apply(itemStack2)
            || super.isRepairable(itemStack, itemStack2);
    }

    public static DyeColor getBaseColor(ItemStack itemStack) {
        return DyeColor.byId(itemStack.getOrCreateNbt("BlockEntityTag").getInt("Base"));
    }
}

