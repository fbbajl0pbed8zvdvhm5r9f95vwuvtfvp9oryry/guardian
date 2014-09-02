package net.minecraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.item.map.MapState;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class EmptyMapItem extends NetworkSyncedItem {
    protected EmptyMapItem() {
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        ItemStack var4 = new ItemStack(Items.FILLED_MAP, 1, var2.getIntState("map"));
        String var5 = "map_" + var4.getData();
        MapState var6 = new MapState(var5);
        var2.replaceState(var5, var6);
        var6.scale = 0;
        var6.method_9308(var3.x, var3.z, var6.scale);
        var6.dimensionId = (byte)var2.dimension.getType();
        var6.markDirty();
        var1.count--;
        if (var1.count <= 0) {
            return var4;
        }

        if (!var3.inventory.insertStack(var4.copy())) {
            var3.dropItem(var4, false);
        }

        var3.incrementStat(Stats.USED[Item.getRawId(this)]);
        return var1;
    }
}

