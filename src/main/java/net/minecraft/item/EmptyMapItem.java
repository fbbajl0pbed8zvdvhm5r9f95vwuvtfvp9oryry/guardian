package net.minecraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.item.map.MapState;
import net.minecraft.world.World;

public class EmptyMapItem extends NetworkSyncedItem {
    protected EmptyMapItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        ItemStack var4 = new ItemStack(Item.MAP, 1, var2.getIntState("map"));
        String var5 = "map_" + var4.getData();
        MapState var6 = new MapState(var5);
        var2.replaceState(var5, var6);
        var6.scale = 0;
        int var7 = 128 * (1 << var6.scale);
        var6.xCenter = (int)(Math.round(var3.x / var7) * var7);
        var6.zCenter = (int)(Math.round(var3.z / var7) * var7);
        var6.dimensionId = (byte)var2.dimension.dimensionType;
        var6.markDirty();
        var1.count--;
        if (var1.count <= 0) {
            return var4;
        }

        if (!var3.inventory.insertStack(var4.copy())) {
            var3.dropStack(var4);
        }

        return var1;
    }
}

