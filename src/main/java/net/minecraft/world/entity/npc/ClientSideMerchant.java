package net.minecraft.world.entity.npc;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

public class ClientSideMerchant implements Merchant {
    private final Player source;
    private MerchantOffers offers = new MerchantOffers();
    private int xp;

    public ClientSideMerchant(Player player) {
        this.source = player;
    }

    public Player getTradingPlayer() {
        return this.source;
    }

    public void setTradingPlayer(@Nullable Player player) {
    }

    public MerchantOffers getOffers() {
        return this.offers;
    }

    @Environment(EnvType.CLIENT)
    public void overrideOffers(MerchantOffers merchantOffers) {
        this.offers = merchantOffers;
    }

    public void notifyTrade(MerchantOffer merchantOffer) {
        merchantOffer.increaseUses();
    }

    public void notifyTradeUpdated(ItemStack itemStack) {
    }

    public Level getLevel() {
        return this.source.level;
    }

    public int getVillagerXp() {
        return this.xp;
    }

    public void overrideXp(int i) {
        this.xp = i;
    }

    public boolean showProgressBar() {
        return true;
    }

    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }
}

