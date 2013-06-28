package net.minecraft.item.itemgroup;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

final class TransportationItemGroup extends ItemGroup {
    TransportationItemGroup(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconMeta() {
        return Block.POWERED_RAIL.id;
    }
}

