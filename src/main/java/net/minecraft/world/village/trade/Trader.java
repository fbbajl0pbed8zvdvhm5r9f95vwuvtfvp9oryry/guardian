package net.minecraft.world.village.trade;

import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public interface Trader {
    void setCustomer(@Nullable PlayerEntity playerEntity);

    @Nullable
    PlayerEntity getCustomer();

    TradeOffers getOffers();

    @Environment(EnvType.CLIENT)
    void setOffers(@Nullable TradeOffers tradeOffers);

    void trade(TradeOffer tradeOffer);

    void updateOffer(ItemStack itemStack);

    World getTradeWorld();

    int m_3942395();

    void m_3964269(int i);

    boolean m_5824296();

    SoundEvent m_7267719();

    default boolean m_9986568() {
        return false;
    }

    default void m_2251918(PlayerEntity playerEntity, Text text, int i) {
        OptionalInt optionalInt = playerEntity.m_4386806(
            new EmptyMenuProvider((ix, playerInventory, playerEntityx) -> new TraderMenu(ix, playerInventory, this), text)
        );
        if (optionalInt.isPresent()) {
            TradeOffers tradeOffers = this.getOffers();
            if (!tradeOffers.isEmpty()) {
                playerEntity.m_8924991(optionalInt.getAsInt(), tradeOffers, i, this.m_3942395(), this.m_5824296(), this.m_9986568());
            }
        }
    }
}

