package net.minecraft.entity.living.mob.passive;

import java.util.Random;
import net.minecraft.world.village.trade.TradeOffers;

interface VillagerEntity__TradeSource {
    void provide(TradeOffers tradeOffers, Random random);
}

