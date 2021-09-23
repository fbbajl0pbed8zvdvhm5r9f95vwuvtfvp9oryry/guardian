package net.minecraft.world.gen.decorator;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;

public record BlockSurvivesFilterDecoratorConfig(BlockState state) implements DecoratorConfig {
    public static final Codec<BlockSurvivesFilterDecoratorConfig> CODEC = BlockState.CODEC
        .fieldOf("state")
        .xmap(BlockSurvivesFilterDecoratorConfig::new, BlockSurvivesFilterDecoratorConfig::state)
        .codec();
}

