package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BeetrootsBlock extends WheatBlock {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);
    private static final Box[] SHAPES = new Box[]{
        new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.25, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.375, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0)
    };

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return 3;
    }

    @Override
    protected Item getSeedItem() {
        return Items.BEETROOT_SEEDS;
    }

    @Override
    protected Item getPlantItem() {
        return Items.BEETROOT;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (random.nextInt(3) == 0) {
            this.canSurviveOrBreak(world, blockPos, blockState);
        } else {
            super.tick(world, blockPos, blockState, random);
        }
    }

    @Override
    protected int getRandomAgeIncrease(World world) {
        return super.getRandomAgeIncrease(world) / 3;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(this.getAgeProperty())];
    }
}

