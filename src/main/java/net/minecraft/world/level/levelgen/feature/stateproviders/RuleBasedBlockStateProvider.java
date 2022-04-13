package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

public record RuleBasedBlockStateProvider(BlockStateProvider fallback, List<Rule> rules) {
    public static final Codec<RuleBasedBlockStateProvider> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockStateProvider.CODEC.fieldOf("fallback").forGetter(RuleBasedBlockStateProvider::fallback), RuleBasedBlockStateProvider.Rule.CODEC.listOf().fieldOf("rules").forGetter(RuleBasedBlockStateProvider::rules)).apply(instance, (BiFunction)(RuleBasedBlockStateProvider::new));
    });

    public RuleBasedBlockStateProvider(BlockStateProvider blockStateProvider, List<Rule> list) {
        this.fallback = blockStateProvider;
        this.rules = list;
    }

    public static RuleBasedBlockStateProvider simple(BlockStateProvider blockStateProvider) {
        return new RuleBasedBlockStateProvider(blockStateProvider, List.of());
    }

    public static RuleBasedBlockStateProvider simple(Block block) {
        return simple((BlockStateProvider)BlockStateProvider.simple(block));
    }

    public BlockState getState(WorldGenLevel worldGenLevel, RandomSource randomSource, BlockPos blockPos) {
        Iterator var4 = this.rules.iterator();

        Rule rule;
        do {
            if (!var4.hasNext()) {
                return this.fallback.getState(randomSource, blockPos);
            }

            rule = (Rule)var4.next();
        } while(!rule.ifTrue().test(worldGenLevel, blockPos));

        return rule.then().getState(randomSource, blockPos);
    }

    public BlockStateProvider fallback() {
        return this.fallback;
    }

    public List<Rule> rules() {
        return this.rules;
    }

    public static record Rule(BlockPredicate ifTrue, BlockStateProvider then) {
        public static final Codec<Rule> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(BlockPredicate.CODEC.fieldOf("if_true").forGetter(Rule::ifTrue), BlockStateProvider.CODEC.fieldOf("then").forGetter(Rule::then)).apply(instance, (BiFunction)(Rule::new));
        });

        public Rule(BlockPredicate blockPredicate, BlockStateProvider blockStateProvider) {
            this.ifTrue = blockPredicate;
            this.then = blockStateProvider;
        }

        public BlockPredicate ifTrue() {
            return this.ifTrue;
        }

        public BlockStateProvider then() {
            return this.then;
        }
    }
}

