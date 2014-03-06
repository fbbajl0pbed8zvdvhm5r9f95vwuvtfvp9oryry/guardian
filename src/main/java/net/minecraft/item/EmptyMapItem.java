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
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        ItemStack var4 = new ItemStack(Items.FILLED_MAP, 1, var2.getSavedDataCount("map"));
        String var5 = "map_" + var4.getMetadata();
        SavedMapData var6 = new SavedMapData(var5);
        var2.setSavedData(var5, var6);
        var6.scale = 0;
        int var7 = 128 * (1 << var6.scale);
        var6.centerX = (int)(Math.round(var3.x / var7) * var7);
        var6.centerZ = (int)(Math.round(var3.z / var7) * var7);
        var6.dimension = (byte)var2.dimension.getId();
        var6.markDirty();
        var1.size--;
        if (var1.size <= 0) {
            return var4;
        }

        if (!var3.inventory.addItem(var4.copy())) {
            var3.dropItem(var4, false);
        }

        var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return var1;
    }
}

