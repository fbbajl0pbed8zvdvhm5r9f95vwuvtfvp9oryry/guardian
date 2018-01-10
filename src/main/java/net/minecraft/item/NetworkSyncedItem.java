package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class NetworkSyncedItem extends Item {
    public NetworkSyncedItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isNetworkSynced() {
        return true;
    }

    @Nullable
    public Packet<?> getUpdatePacket(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        return null;
    }
}

