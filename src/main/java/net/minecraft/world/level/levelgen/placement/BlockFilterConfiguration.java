package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public record BlockFilterConfiguration(List<Block> allowed, List<Block> disallowed, BlockPos offset) implements DecoratorConfiguration {
    public static final Codec<BlockFilterConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Registry.BLOCK.listOf().optionalFieldOf("allowed", List.of()).forGetter(BlockFilterConfiguration::allowed), Registry.BLOCK.listOf().optionalFieldOf("disallowed", List.of()).forGetter(BlockFilterConfiguration::disallowed), BlockPos.CODEC.fieldOf("offset").forGetter(BlockFilterConfiguration::offset)).apply(instance, (Function3)(BlockFilterConfiguration::new));
    });

    public BlockFilterConfiguration(List<Block> list, List<Block> list2, BlockPos blockPos) {
        this.allowed = list;
        this.disallowed = list2;
        this.offset = blockPos;
    }

    public List<Block> allowed() {
        return this.allowed;
    }

    public List<Block> disallowed() {
        return this.disallowed;
    }

    public BlockPos offset() {
        return this.offset;
    }
}

