package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;

public class ClayBlock extends Block {
    private BlockPattern dragonRespawnPattern;

    public ClayBlock() {
        super(Material.CLAY);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.CLAY_BALL;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 4;
    }

    protected BlockPattern getDragonRespawnPattern() {
        if (this.dragonRespawnPattern == null) {
            this.dragonRespawnPattern = BlockPatternBuilder.start()
                .aisle("##  ##", "##  ##", "  ##  ", " #### ", " #### ", " #  # ")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.CLAY)))
                .build();
        }

        return this.dragonRespawnPattern;
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        this.checkDragonRespawn(world, blockPos);
    }

    private void checkDragonRespawn(World world, BlockPos blockPos) {
        BlockPattern.Match match = this.getDragonRespawnPattern().find(world, blockPos);
        if (match != null) {
            for (int i = 0; i < this.getDragonRespawnPattern().getHeight(); i++) {
                for (int j = 0; j < this.getDragonRespawnPattern().getWidth(); j++) {
                    world.setBlockState(match.getBlock(i, j, 0).getPos(), Blocks.AIR.defaultState(), 2);
                }
            }

            if (!world.isClient && world.dimension instanceof TheEndDimension) {
                DragonFight dragonFight = ((TheEndDimension)world.dimension).getDragonFight();
                if (dragonFight != null) {
                    dragonFight.respawn();
                }
            }

            for (int k = 0; k < this.getDragonRespawnPattern().getHeight(); k++) {
                for (int l = 0; l < this.getDragonRespawnPattern().getWidth(); l++) {
                    BlockPointer blockPointer = match.getBlock(k, l, 0);
                    world.onBlockChanged(blockPointer.getPos(), Blocks.AIR);
                }
            }
        }
    }
}

