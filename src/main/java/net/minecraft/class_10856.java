package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.gen.stateprovider.BlockStateProvider;
import net.minecraft.world.gen.treedecorator.TreeDecorator;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;

public class class_10856 extends TreeDecorator {
    public static final MapCodec<class_10856> field_57824 = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(treeDecorator -> treeDecorator.field_57825),
                BlockStateProvider.TYPE_CODEC.fieldOf("block_provider").forGetter(treeDecorator -> treeDecorator.field_57826),
                Codecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(treeDecorator -> treeDecorator.field_57827)
            )
            .apply(instance, class_10856::new)
    );
    private final float field_57825;
    private final BlockStateProvider field_57826;
    private final List<Direction> field_57827;

    public class_10856(float f, BlockStateProvider blockStateProvider, List<Direction> list) {
        this.field_57825 = f;
        this.field_57826 = blockStateProvider;
        this.field_57827 = list;
    }

    @Override
    public void generate(TreeDecorator.Generator generator) {
        Random random = generator.getRandom();

        for (BlockPos blockPos : Util.copyShuffled(generator.getLogPositions(), random)) {
            Direction direction = Util.getRandom(this.field_57827, random);
            BlockPos blockPos2 = blockPos.offset(direction);
            if (random.nextFloat() <= this.field_57825 && generator.isAir(blockPos2)) {
                generator.replace(blockPos2, this.field_57826.get(random, blockPos2));
            }
        }
    }

    @Override
    protected TreeDecoratorType<?> getType() {
        return TreeDecoratorType.ATTACHED_TO_LOGS;
    }
}

