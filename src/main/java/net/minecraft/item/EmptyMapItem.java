package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;

public class EmptyMapItem extends NetworkSyncedItem {
    protected EmptyMapItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = new ItemStack(Items.FILLED_MAP, 1, world.getSavedDataCount("map"));
        String string = "map_" + itemStack.getMetadata();
        SavedMapData savedMapData = new SavedMapData(string);
        world.setSavedData(string, savedMapData);
        savedMapData.scale = 0;
        savedMapData.updateCenter(playerEntity.x, playerEntity.z, savedMapData.scale);
        savedMapData.dimension = (byte)world.dimension.getType().getId();
        savedMapData.trackingPosition = true;
        savedMapData.markDirty();
        ItemStack itemStack2 = playerEntity.getItemInHand(interactionHand);
        itemStack2.decrease(1);
        if (itemStack2.isEmpty()) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        }

        if (!playerEntity.inventory.addItem(itemStack.copy())) {
            playerEntity.dropItem(itemStack, false);
        }

        playerEntity.incrementStat(Stats.itemUsed(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
    }
}

