package net.minecraft.world.village.trade;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface Trader {
    void setCustomer(@Nullable PlayerEntity playerEntity);

    @Nullable
    PlayerEntity getCustomer();

    @Nullable
    TradeOffers getOffers(PlayerEntity playerEntity);

    @Environment(EnvType.CLIENT)
    void setOffers(@Nullable TradeOffers tradeOffers);

    void trade(TradeOffer tradeOffer);

    void updateOffer(ItemStack itemStack);

    Text getDisplayName();

    World getTradeWorld();

    BlockPos getTradePos();
}

