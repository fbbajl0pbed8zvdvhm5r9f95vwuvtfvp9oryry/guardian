package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MatchingBlockTagPredicate extends StateTestingPredicate {
    final TagKey<Block> tag;
    public static final Codec<MatchingBlockTagPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return stateTestingCodec(instance).and((App)TagKey.codec(Registries.BLOCK).fieldOf("tag").forGetter((matchingBlockTagPredicate) -> {
            return matchingBlockTagPredicate.tag;
        })).apply(instance, (BiFunction)(MatchingBlockTagPredicate::new));
    });

    protected MatchingBlockTagPredicate(Vec3i vec3i, TagKey<Block> tagKey) {
        super(vec3i);
        this.tag = tagKey;
    }

    protected boolean test(BlockState blockState) {
        return blockState.is(this.tag);
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BLOCK_TAG;
    }
}

