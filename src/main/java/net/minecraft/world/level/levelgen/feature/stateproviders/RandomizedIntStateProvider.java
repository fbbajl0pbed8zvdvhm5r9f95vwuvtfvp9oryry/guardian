package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class RandomizedIntStateProvider extends BlockStateProvider {
    public static final Codec<RandomizedIntStateProvider> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockStateProvider.CODEC.fieldOf("source").forGetter((randomizedIntStateProvider) -> {
            return randomizedIntStateProvider.source;
        }), Codec.STRING.fieldOf("property").forGetter((randomizedIntStateProvider) -> {
            return randomizedIntStateProvider.propertyName;
        }), IntProvider.CODEC.fieldOf("values").forGetter((randomizedIntStateProvider) -> {
            return randomizedIntStateProvider.values;
        })).apply(instance, (Function3)(RandomizedIntStateProvider::new));
    });
    private final BlockStateProvider source;
    private final String propertyName;
    @Nullable
    private IntegerProperty property;
    private final IntProvider values;

    public RandomizedIntStateProvider(BlockStateProvider blockStateProvider, IntegerProperty integerProperty, IntProvider intProvider) {
        this.source = blockStateProvider;
        this.property = integerProperty;
        this.propertyName = integerProperty.getName();
        this.values = intProvider;
        Collection<Integer> collection = integerProperty.getPossibleValues();

        for(int i = intProvider.getMinValue(); i <= intProvider.getMaxValue(); ++i) {
            if (!collection.contains(i)) {
                String var10002 = integerProperty.getName();
                throw new IllegalArgumentException("Property value out of range: " + var10002 + ": " + i);
            }
        }

    }

    public RandomizedIntStateProvider(BlockStateProvider blockStateProvider, String string, IntProvider intProvider) {
        this.source = blockStateProvider;
        this.propertyName = string;
        this.values = intProvider;
    }

    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.RANDOMIZED_INT_STATE_PROVIDER;
    }

    public BlockState getState(RandomSource randomSource, BlockPos blockPos) {
        BlockState blockState = this.source.getState(randomSource, blockPos);
        if (this.property == null || !blockState.hasProperty(this.property)) {
            this.property = findProperty(blockState, this.propertyName);
        }

        return (BlockState)blockState.setValue(this.property, this.values.sample(randomSource));
    }

    private static IntegerProperty findProperty(BlockState blockState, String string) {
        Collection<Property<?>> collection = blockState.getProperties();
        Optional<IntegerProperty> optional = collection.stream().filter((property) -> {
            return property.getName().equals(string);
        }).filter((property) -> {
            return property instanceof IntegerProperty;
        }).map((property) -> {
            return (IntegerProperty)property;
        }).findAny();
        return (IntegerProperty)optional.orElseThrow(() -> {
            return new IllegalArgumentException("Illegal property: " + string);
        });
    }
}

