package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    private final Block host;
    private static final Map<Block, Block> BLOCKS_BY_HOST = Maps.newIdentityHashMap();

    public InfestedBlock(Block block) {
        super(Material.CLAY);
        this.host = block;
        BLOCKS_BY_HOST.put(block, this);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    public Block getHost() {
        return this.host;
    }

    public static boolean canBeInfested(BlockState blockState) {
        return BLOCKS_BY_HOST.containsKey(blockState.getBlock());
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(this.host);
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        if (!world.isClient && world.getGameRules().getBoolean("doTileDrops")) {
            SilverfishEntity silverfishEntity = new SilverfishEntity(world);
            silverfishEntity.setPositionAndAngles(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, 0.0F, 0.0F);
            world.addEntity(silverfishEntity);
            silverfishEntity.animateSpawn();
        }
    }

    public static BlockState byHost(Block block) {
        return BLOCKS_BY_HOST.get(block).defaultState();
    }
}

