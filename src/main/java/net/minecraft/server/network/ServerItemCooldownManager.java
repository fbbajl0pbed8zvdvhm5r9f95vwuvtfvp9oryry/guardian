package net.minecraft.server.network;

import net.minecraft.entity.living.player.ItemCooldownManager;
import net.minecraft.item.Item;
import net.minecraft.network.packet.s2c.play.ItemCooldownS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ServerItemCooldownManager extends ItemCooldownManager {
    private final ServerPlayerEntity player;

    public ServerItemCooldownManager(ServerPlayerEntity serverPlayerEntity) {
        this.player = serverPlayerEntity;
    }

    @Override
    protected void onCooldownUpdate(Item item, int i) {
        super.onCooldownUpdate(item, i);
        this.player.networkHandler.sendPacket(new ItemCooldownS2CPacket(item, i));
    }

    @Override
    protected void onCooldownUpdate(Item item) {
        super.onCooldownUpdate(item);
        this.player.networkHandler.sendPacket(new ItemCooldownS2CPacket(item, 0));
    }
}

