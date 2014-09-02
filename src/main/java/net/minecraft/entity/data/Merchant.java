package net.minecraft.entity.data;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderInventory;
import net.minecraft.village.TraderOfferList;

@Environment(EnvType.CLIENT)
public class Merchant implements Trader {
    private TraderInventory inventory;
    private PlayerEntity player;
    private TraderOfferList list;
    private Text name;

    public Merchant(PlayerEntity var1, Text var2) {
        this.player = var1;
        this.name = var2;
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
        var1.use();
    }

    @Override
    public void method_5501(ItemStack var1) {
    }

    @Override
    public Text getName() {
        return this.name != null ? this.name : new TranslatableText("entity.Villager.name");
    }
}

