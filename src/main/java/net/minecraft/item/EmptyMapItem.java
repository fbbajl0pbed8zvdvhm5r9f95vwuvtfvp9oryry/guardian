package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;

public class EmptyMapItem extends NetworkSyncedItem {
    protected EmptyMapItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        ItemStack itemStack2 = new ItemStack(Items.FILLED_MAP, 1, world.getSavedDataCount("map"));
        String string = "map_" + itemStack2.getMetadata();
        SavedMapData savedMapData = new SavedMapData(string);
        world.setSavedData(string, savedMapData);
        savedMapData.scale = 0;
        savedMapData.updateCenter(playerEntity.x, playerEntity.z, savedMapData.scale);
        savedMapData.dimension = (byte)world.dimension.getId();
        savedMapData.markDirty();
        itemStack.size--;
        if (itemStack.size <= 0) {
            return itemStack2;
        }

        if (!playerEntity.inventory.addItem(itemStack2.copy())) {
            playerEntity.dropItem(itemStack2, false);
        }

        playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return itemStack;
    }
}

