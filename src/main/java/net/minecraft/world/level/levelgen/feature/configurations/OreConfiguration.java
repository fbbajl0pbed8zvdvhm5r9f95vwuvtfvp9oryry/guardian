package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockPredicate;

public class OreConfiguration implements FeatureConfiguration {
    public static final Codec<OreConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(OreConfiguration.Predicates.CODEC.fieldOf("target").forGetter((oreConfiguration) -> {
            return oreConfiguration.target;
        }), BlockState.CODEC.fieldOf("state").forGetter((oreConfiguration) -> {
            return oreConfiguration.state;
        }), Codec.INT.fieldOf("size").withDefault((int)0).forGetter((oreConfiguration) -> {
            return oreConfiguration.size;
        })).apply(instance, (Function3)(OreConfiguration::new));
    });
    public final Predicates target;
    public final int size;
    public final BlockState state;

    public OreConfiguration(Predicates predicates, BlockState blockState, int i) {
        this.size = i;
        this.state = blockState;
        this.target = predicates;
    }

    public static enum Predicates implements StringRepresentable {
        NATURAL_STONE("natural_stone", (blockState) -> {
            if (blockState == null) {
                return false;
            } else {
                return blockState.is(Blocks.STONE) || blockState.is(Blocks.GRANITE) || blockState.is(Blocks.DIORITE) || blockState.is(Blocks.ANDESITE);
            }
        }),
        NETHERRACK("netherrack", new BlockPredicate(Blocks.NETHERRACK)),
        NETHER_ORE_REPLACEABLES("nether_ore_replaceables", (blockState) -> {
            if (blockState == null) {
                return false;
            } else {
                return blockState.is(Blocks.NETHERRACK) || blockState.is(Blocks.BASALT) || blockState.is(Blocks.BLACKSTONE);
            }
        });

        public static final Codec<Predicates> CODEC = StringRepresentable.fromEnum(Predicates::values, Predicates::byName);
        private static final Map<String, Predicates> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Predicates::getName, (predicates) -> {
            return predicates;
        }));
        private final String name;
        private final Predicate<BlockState> predicate;

        private Predicates(String string, Predicate predicate) {
            this.name = string;
            this.predicate = predicate;
        }

        public String getName() {
            return this.name;
        }

        public static Predicates byName(String string) {
            return (Predicates)BY_NAME.get(string);
        }

        public Predicate<BlockState> getPredicate() {
            return this.predicate;
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

