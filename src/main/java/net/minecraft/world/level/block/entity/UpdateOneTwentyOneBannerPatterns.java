package net.minecraft.world.level.block.entity;

import net.minecraft.data.worldgen.BootstrapContext;

public interface UpdateOneTwentyOneBannerPatterns {
    static void bootstrap(BootstrapContext<BannerPattern> context) {
        BannerPatterns.register(context, BannerPatterns.FLOW);
        BannerPatterns.register(context, BannerPatterns.GUSTER);
    }
}

