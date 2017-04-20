package net.minecraft.client.world.villager.trade;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;

@Environment(EnvType.CLIENT)
public class ClientTrader implements Trader {
    private final TraderInventory traderInventory;
    private final PlayerEntity player;
    private TradeOffers offers;
    private final Text customName;

    public ClientTrader(PlayerEntity playerEntity, Text text) {
        this.player = playerEntity;
        this.customName = text;
        this.traderInventory = new TraderInventory(playerEntity, this);
    }

    @Nullable
    @Override
    public PlayerEntity getCustomer() {
        return this.player;
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
    }

    @Nullable
    @Override
    public TradeOffers getOffers(PlayerEntity playerEntity) {
        return this.offers;
    }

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
    public Text getDisplayName() {
        return this.customName != null ? this.customName : new TranslatableText("entity.Villager.name");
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

