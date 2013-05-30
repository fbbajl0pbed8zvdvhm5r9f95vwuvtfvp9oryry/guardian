package net.minecraft.client.world.villager.trade;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

@Environment(EnvType.CLIENT)
public class ClientTrader implements Trader {
    private TraderInventory traderInventory;
    private PlayerEntity player;
    private TradeOffers offers;

    public ClientTrader(PlayerEntity var1) {
        this.player = var1;
        this.traderInventory = new TraderInventory(var1, this);
    }

    @Override
    public PlayerEntity getCustomer() {
        return this.player;
    }

    @Override
    public void setCustomer(PlayerEntity var1) {
    }

    @Override
    public TradeOffers getOffers(PlayerEntity var1) {
        return this.offers;
    }

    @Override
    public void setOffers(TradeOffers var1) {
        this.offers = var1;
    }

    @Override
    public void trade(TradeOffer var1) {
    }

    @Override
    public void updateOffer(ItemStack var1) {
    }
}

