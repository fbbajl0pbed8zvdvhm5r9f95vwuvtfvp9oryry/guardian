package net.minecraft.client.world.villager.trade;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class ClientTrader implements Trader {
    private final TraderInventory traderInventory;
    private final PlayerEntity player;
    private TradeOffers offers = new TradeOffers();

    public ClientTrader(PlayerEntity playerEntity) {
        this.player = playerEntity;
        this.traderInventory = new TraderInventory(this);
    }

    @Nullable
    @Override
    public PlayerEntity getCustomer() {
        return this.player;
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
    }

    @Override
    public TradeOffers getOffers() {
        return this.offers;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setOffers(@Nullable TradeOffers tradeOffers) {
        this.offers = tradeOffers;
    }

    @Override
    public void trade(TradeOffer tradeOffer) {
        tradeOffer.use();
    }

    @Override
    public void updateOffer(ItemStack itemStack) {
    }

    @Override
    public World getTradeWorld() {
        return this.player.world;
    }

    @Override
    public BlockPos getTradePos() {
        return new BlockPos(this.player);
    }
}

