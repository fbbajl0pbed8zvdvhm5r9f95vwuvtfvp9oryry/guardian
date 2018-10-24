package net.minecraft.block;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;

public class PlayerWallSkullBlock extends WallSkullBlock {
    protected PlayerWallSkullBlock(Block.Properties properties) {
        super(FloorSkullBlock.Types.PLAYER, properties);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        Blocks.PLAYER_HEAD.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
    }

    @Override
    public List<ItemStack> getDropItems(BlockState blockState, LootContext.Builder builder) {
        return Blocks.PLAYER_HEAD.getDropItems(blockState, builder);
    }
}

