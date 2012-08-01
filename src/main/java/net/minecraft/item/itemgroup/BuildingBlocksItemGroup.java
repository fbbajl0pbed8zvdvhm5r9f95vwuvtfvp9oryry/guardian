package net.minecraft.item.itemgroup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;

final class BuildingBlocksItemGroup extends ItemGroup {
    BuildingBlocksItemGroup(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconMeta() {
        return Item.GOLD_SWORD.id;
    }
}

