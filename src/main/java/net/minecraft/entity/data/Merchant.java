package net.minecraft.entity.data;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderInventory;
import net.minecraft.village.TraderOfferList;

@Environment(EnvType.CLIENT)
public class Merchant implements Trader {
    private TraderInventory inventory;
    private PlayerEntity player;
    private TraderOfferList list;

    public Merchant(PlayerEntity var1) {
        this.player = var1;
        this.inventory = new TraderInventory(var1, this);
    }

    @Override
    public PlayerEntity getCurrentCustomer() {
        return this.player;
    }

    @Override
    public void setCurrentCustomer(PlayerEntity var1) {
    }

    @Override
    public TraderOfferList getOffers(PlayerEntity var1) {
        return this.list;
    }

    @Override
    public void setTraderOfferList(TraderOfferList var1) {
        this.list = var1;
    }

    @Override
    public void trade(TradeOffer var1) {
    }

    @Override
    public void method_5501(ItemStack var1) {
    }
}

