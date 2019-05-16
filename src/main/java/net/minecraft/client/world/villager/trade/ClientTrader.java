package net.minecraft.client.world.villager.trade;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

public class ClientTrader implements Trader {
    private final TraderInventory traderInventory;
    private final PlayerEntity player;
    private TradeOffers offers = new TradeOffers();
    private int f_99308680;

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
    public int m_34899738() {
        return this.f_99308680;
    }

    @Override
    public void m_02960218(int i) {
        this.f_99308680 = i;
    }

    @Override
    public boolean m_90346234() {
        return true;
    }

    @Override
    public SoundEvent m_77066963() {
        return SoundEvents.ENTITY_VILLAGER_YES;
    }
}

