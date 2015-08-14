package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ShieldItem extends Item {
    public ShieldItem() {
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
        this.setHasCustomData(true);
        this.setMaxDamage(180);
        this.addProperty(new Identifier("blocking"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, World world, LivingEntity livingEntity) {
                return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getItemInUse() == itemStack ? 1.0F : 0.0F;
            }
        });
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return super.useOn(itemStack, playerEntity, world, blockPos, interactionHand, direction, f, g, h);
    }

    @Override
    public String getName(ItemStack itemStack) {
        String string = "item.shield.";
        DyeColor dyeColor = BannerItem.getBaseColor(itemStack);
        string = string + dyeColor.getName() + ".name";
        return I18n.translate(string);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        BannerItem.addHoverText(itemStack, list);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        if (i == 0) {
            return 16777215;
        }

        DyeColor dyeColor = BannerItem.getBaseColor(itemStack);
        return dyeColor.getMapColor().color;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (DyeColor dyeColor : DyeColor.values()) {
            NbtCompound nbtCompound = new NbtCompound();
            BannerBlockEntity.writeNbt(nbtCompound, dyeColor.getMetadata(), null);
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.put("BlockEntityTag", nbtCompound);
            ItemStack itemStack = new ItemStack(item, 1, 0);
            itemStack.setNbt(nbtCompound2);
            list.add(itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public CreativeModeTab getCreativeModeTab() {
        return CreativeModeTab.COMBAT;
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
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack2.getItem() == Item.byBlock(Blocks.PLANKS) ? true : super.isRepairable(itemStack, itemStack2);
    }
}

