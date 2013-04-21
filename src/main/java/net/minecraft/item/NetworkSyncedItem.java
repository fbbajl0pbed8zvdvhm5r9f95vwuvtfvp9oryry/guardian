package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class NetworkSyncedItem extends Item {
    protected NetworkSyncedItem(int var1) {
        super(var1);
    }

    @Override
    public boolean isNetworkSynced() {
        return true;
    }

    public Packet getUpdatePacket(ItemStack var1, World var2, PlayerEntity var3) {
        return null;
    }
}

