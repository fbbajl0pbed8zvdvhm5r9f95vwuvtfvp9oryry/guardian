package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import org.jspecify.annotations.Nullable;

public record RuleBasedBlockStateProvider(@Nullable BlockStateProvider fallback, List<RuleBasedBlockStateProvider.Rule> rules) {
    public static final Codec<RuleBasedBlockStateProvider> CODEC = RecordCodecBuilder.create(
        i -> i.group(
                BlockStateProvider.CODEC.optionalFieldOf("fallback").forGetter(provider -> Optional.ofNullable(provider.fallback())),
                RuleBasedBlockStateProvider.Rule.CODEC.listOf().fieldOf("rules").forGetter(RuleBasedBlockStateProvider::rules)
            )
            .apply(i, RuleBasedBlockStateProvider::new)
    );

    private RuleBasedBlockStateProvider(final Optional<BlockStateProvider> fallback, final List<RuleBasedBlockStateProvider.Rule> rules) {
        this(fallback.orElse(null), rules);
    }

    public static RuleBasedBlockStateProvider always(final BlockStateProvider provider) {
        return new RuleBasedBlockStateProvider(provider, List.of());
    }

    public static RuleBasedBlockStateProvider always(final Block block) {
        return always(BlockStateProvider.simple(block));
    }

    public static RuleBasedBlockStateProvider ifTrueThenProvide(final BlockPredicate ifTrue, final Block thenProvide) {
        return ifTrueThenProvide(ifTrue, BlockStateProvider.simple(thenProvide));
    }

    public static RuleBasedBlockStateProvider ifTrueThenProvide(final BlockPredicate ifTrue, final BlockStateProvider thenProvide) {
        return new RuleBasedBlockStateProvider((BlockStateProvider)null, List.of(new RuleBasedBlockStateProvider.Rule(ifTrue, thenProvide)));
    }

    public @Nullable BlockState getState(final WorldGenLevel level, final RandomSource random, final BlockPos pos) {
        for (RuleBasedBlockStateProvider.Rule rule : this.rules) {
            if (rule.ifTrue().test(level, pos)) {
                return rule.then().getState(random, pos);
            }
        }

        return this.fallback == null ? null : this.fallback.getState(random, pos);
    }

    public record Rule(BlockPredicate ifTrue, BlockStateProvider then) {
        public static final Codec<RuleBasedBlockStateProvider.Rule> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                    BlockPredicate.CODEC.fieldOf("if_true").forGetter(RuleBasedBlockStateProvider.Rule::ifTrue),
                    BlockStateProvider.CODEC.fieldOf("then").forGetter(RuleBasedBlockStateProvider.Rule::then)
                )
                .apply(i, RuleBasedBlockStateProvider.Rule::new)
        );
    }
}

