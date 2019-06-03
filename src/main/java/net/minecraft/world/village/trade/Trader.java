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

    int m_34899738();

    void m_02960218(int i);

    boolean m_90346234();

    SoundEvent m_77066963();

    default boolean m_31302445() {
        return false;
    }

    default void m_52922416(PlayerEntity playerEntity, Text text, int i) {
        OptionalInt optionalInt = playerEntity.m_82890790(
            new EmptyMenuProvider((ix, playerInventory, playerEntityx) -> new TraderMenu(ix, playerInventory, this), text)
        );
        if (optionalInt.isPresent()) {
            TradeOffers tradeOffers = this.getOffers();
            if (!tradeOffers.isEmpty()) {
                playerEntity.m_71098426(optionalInt.getAsInt(), tradeOffers, i, this.m_34899738(), this.m_90346234(), this.m_31302445());
            }
        }
    }
}

