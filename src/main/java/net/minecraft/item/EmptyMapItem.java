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
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack2 = new ItemStack(Items.FILLED_MAP, 1, world.getSavedDataCount("map"));
        String string = "map_" + itemStack2.getMetadata();
        SavedMapData savedMapData = new SavedMapData(string);
        world.setSavedData(string, savedMapData);
        savedMapData.scale = 2;
        savedMapData.updateCenter(playerEntity.x, playerEntity.z, savedMapData.scale);
        savedMapData.dimension = (byte)world.dimension.getType().getId();
        savedMapData.trackingPosition = true;
        savedMapData.markDirty();
        itemStack.size--;
        if (itemStack.size <= 0) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
        }

        if (!playerEntity.inventory.addItem(itemStack2.copy())) {
            playerEntity.dropItem(itemStack2, false);
        }

        playerEntity.incrementStat(Stats.itemUsed(Item.getId(this)));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

