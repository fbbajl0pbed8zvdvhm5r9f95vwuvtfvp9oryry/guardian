package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Function11;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.blockplacers.BlockPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class RandomPatchConfiguration implements FeatureConfiguration {
    public static final Codec<RandomPatchConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockStateProvider.CODEC.fieldOf("state_provider").forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.stateProvider;
        }), BlockPlacer.CODEC.fieldOf("block_placer").forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.blockPlacer;
        }), BlockState.CODEC.listOf().fieldOf("whitelist").forGetter((randomPatchConfiguration) -> {
            return (List)randomPatchConfiguration.whitelist.stream().map(Block::defaultBlockState).collect(Collectors.toList());
        }), BlockState.CODEC.listOf().fieldOf("blacklist").forGetter((randomPatchConfiguration) -> {
            return ImmutableList.copyOf((Collection)randomPatchConfiguration.blacklist);
        }), ExtraCodecs.POSITIVE_INT.fieldOf("tries").orElse(128).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.tries;
        }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("xspread").orElse(7).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.xspread;
        }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("yspread").orElse(3).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.yspread;
        }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("zspread").orElse(7).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.zspread;
        }), Codec.BOOL.fieldOf("can_replace").orElse(false).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.canReplace;
        }), Codec.BOOL.fieldOf("project").orElse(true).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.project;
        }), Codec.BOOL.fieldOf("need_water").orElse(false).forGetter((randomPatchConfiguration) -> {
            return randomPatchConfiguration.needWater;
        })).apply(instance, (Function11)(RandomPatchConfiguration::new));
    });
    public final BlockStateProvider stateProvider;
    public final BlockPlacer blockPlacer;
    public final Set<Block> whitelist;
    public final Set<BlockState> blacklist;
    public final int tries;
    public final int xspread;
    public final int yspread;
    public final int zspread;
    public final boolean canReplace;
    public final boolean project;
    public final boolean needWater;

    private RandomPatchConfiguration(BlockStateProvider blockStateProvider, BlockPlacer blockPlacer, List<BlockState> list, List<BlockState> list2, int i, int j, int k, int l, boolean bl, boolean bl2, boolean bl3) {
        this(blockStateProvider, blockPlacer, (Set)((Set)list.stream().map(BlockBehaviour.BlockStateBase::getBlock).collect(Collectors.toSet())), (Set)ImmutableSet.copyOf((Collection)list2), i, j, k, l, bl, bl2, bl3);
    }

    private RandomPatchConfiguration(BlockStateProvider blockStateProvider, BlockPlacer blockPlacer, Set<Block> set, Set<BlockState> set2, int i, int j, int k, int l, boolean bl, boolean bl2, boolean bl3) {
        this.stateProvider = blockStateProvider;
        this.blockPlacer = blockPlacer;
        this.whitelist = set;
        this.blacklist = set2;
        this.tries = i;
        this.xspread = j;
        this.yspread = k;
        this.zspread = l;
        this.canReplace = bl;
        this.project = bl2;
        this.needWater = bl3;
    }

    public static class GrassConfigurationBuilder {
        private final BlockStateProvider stateProvider;
        private final BlockPlacer blockPlacer;
        private Set<Block> whitelist = ImmutableSet.of();
        private Set<BlockState> blacklist = ImmutableSet.of();
        private int tries = 64;
        private int xspread = 7;
        private int yspread = 3;
        private int zspread = 7;
        private boolean canReplace;
        private boolean project = true;
        private boolean needWater;

        public GrassConfigurationBuilder(BlockStateProvider blockStateProvider, BlockPlacer blockPlacer) {
            this.stateProvider = blockStateProvider;
            this.blockPlacer = blockPlacer;
        }

        public GrassConfigurationBuilder whitelist(Set<Block> set) {
            this.whitelist = set;
            return this;
        }

        public GrassConfigurationBuilder blacklist(Set<BlockState> set) {
            this.blacklist = set;
            return this;
        }

        public GrassConfigurationBuilder tries(int i) {
            this.tries = i;
            return this;
        }

        public GrassConfigurationBuilder xspread(int i) {
            this.xspread = i;
            return this;
        }

        public GrassConfigurationBuilder yspread(int i) {
            this.yspread = i;
            return this;
        }

        public GrassConfigurationBuilder zspread(int i) {
            this.zspread = i;
            return this;
        }

        public GrassConfigurationBuilder canReplace() {
            this.canReplace = true;
            return this;
        }

        public GrassConfigurationBuilder noProjection() {
            this.project = false;
            return this;
        }

        public GrassConfigurationBuilder needWater() {
            this.needWater = true;
            return this;
        }

        public RandomPatchConfiguration build() {
            return new RandomPatchConfiguration(this.stateProvider, this.blockPlacer, this.whitelist, this.blacklist, this.tries, this.xspread, this.yspread, this.zspread, this.canReplace, this.project, this.needWater);
        }
    }
}

