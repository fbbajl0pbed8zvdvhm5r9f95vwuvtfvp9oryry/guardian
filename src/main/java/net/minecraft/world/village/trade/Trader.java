package net.minecraft.world.village.trade;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public interface Trader {
    void setCustomer(PlayerEntity playerEntity);

    PlayerEntity getCustomer();

    TradeOffers getOffers(PlayerEntity playerEntity);

    @Environment(EnvType.CLIENT)
    void setOffers(TradeOffers tradeOffers);

    void trade(TradeOffer tradeOffer);

    void updateOffer(ItemStack itemStack);

    Text getDisplayName();
}

