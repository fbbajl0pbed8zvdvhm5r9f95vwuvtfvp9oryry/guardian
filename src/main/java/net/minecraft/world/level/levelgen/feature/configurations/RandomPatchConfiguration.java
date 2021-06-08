package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
    public static final Codec<RandomPatchConfiguration> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockStateProvider.CODEC.fieldOf("state_provider").forGetter(randomPatchConfiguration -> randomPatchConfiguration.stateProvider),
                BlockPlacer.CODEC.fieldOf("block_placer").forGetter(randomPatchConfiguration -> randomPatchConfiguration.blockPlacer),
                BlockState.CODEC
                    .listOf()
                    .fieldOf("whitelist")
                    .forGetter(
                        randomPatchConfiguration -> randomPatchConfiguration.whitelist.stream().map(Block::defaultBlockState).collect(Collectors.toList())
                    ),
                BlockState.CODEC.listOf().fieldOf("blacklist").forGetter(randomPatchConfiguration -> ImmutableList.copyOf(randomPatchConfiguration.blacklist)),
                ExtraCodecs.POSITIVE_INT.fieldOf("tries").orElse(128).forGetter(randomPatchConfiguration -> randomPatchConfiguration.tries),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("xspread").orElse(7).forGetter(randomPatchConfiguration -> randomPatchConfiguration.xspread),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("yspread").orElse(3).forGetter(randomPatchConfiguration -> randomPatchConfiguration.yspread),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("zspread").orElse(7).forGetter(randomPatchConfiguration -> randomPatchConfiguration.zspread),
                Codec.BOOL.fieldOf("can_replace").orElse(false).forGetter(randomPatchConfiguration -> randomPatchConfiguration.canReplace),
                Codec.BOOL.fieldOf("project").orElse(true).forGetter(randomPatchConfiguration -> randomPatchConfiguration.project),
                Codec.BOOL.fieldOf("need_water").orElse(false).forGetter(randomPatchConfiguration -> randomPatchConfiguration.needWater)
            )
            .apply(instance, RandomPatchConfiguration::new)
    );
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

    private RandomPatchConfiguration(
        BlockStateProvider stateProvider,
        BlockPlacer blockPlacer,
        List<BlockState> whitelist,
        List<BlockState> blacklist,
        int tries,
        int xspread,
        int yspread,
        int zspread,
        boolean canReplace,
        boolean project,
        boolean needWater
    ) {
        this(
            stateProvider,
            blockPlacer,
            whitelist.stream().map(BlockBehaviour.BlockStateBase::getBlock).collect(Collectors.toSet()),
            ImmutableSet.copyOf(blacklist),
            tries,
            xspread,
            yspread,
            zspread,
            canReplace,
            project,
            needWater
        );
    }

    RandomPatchConfiguration(
        BlockStateProvider stateProvider,
        BlockPlacer blockPlacer,
        Set<Block> whitelist,
        Set<BlockState> blacklist,
        int tries,
        int xspread,
        int yspread,
        int zspread,
        boolean canReplace,
        boolean project,
        boolean needWater
    ) {
        this.stateProvider = stateProvider;
        this.blockPlacer = blockPlacer;
        this.whitelist = whitelist;
        this.blacklist = blacklist;
        this.tries = tries;
        this.xspread = xspread;
        this.yspread = yspread;
        this.zspread = zspread;
        this.canReplace = canReplace;
        this.project = project;
        this.needWater = needWater;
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

        public GrassConfigurationBuilder(BlockStateProvider stateProvider, BlockPlacer blockPlacer) {
            this.stateProvider = stateProvider;
            this.blockPlacer = blockPlacer;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder whitelist(Set<Block> whitelist) {
            this.whitelist = whitelist;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder blacklist(Set<BlockState> blacklist) {
            this.blacklist = blacklist;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder tries(int tries) {
            this.tries = tries;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder xspread(int xSpread) {
            this.xspread = xSpread;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder yspread(int ySpread) {
            this.yspread = ySpread;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder zspread(int zSpread) {
            this.zspread = zSpread;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder canReplace() {
            this.canReplace = true;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder noProjection() {
            this.project = false;
            return this;
        }

        public RandomPatchConfiguration.GrassConfigurationBuilder needWater() {
            this.needWater = true;
            return this;
        }

        public RandomPatchConfiguration build() {
            return new RandomPatchConfiguration(
                this.stateProvider,
                this.blockPlacer,
                this.whitelist,
                this.blacklist,
                this.tries,
                this.xspread,
                this.yspread,
                this.zspread,
                this.canReplace,
                this.project,
                this.needWater
            );
        }
    }
}

