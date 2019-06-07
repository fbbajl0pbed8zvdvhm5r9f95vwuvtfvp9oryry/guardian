package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    private final Block host;
    private static final Map<Block, Block> BLOCKS_BY_HOST = Maps.newIdentityHashMap();

    public InfestedBlock(Block block, Block.Properties properties) {
        super(properties);
        this.host = block;
        BLOCKS_BY_HOST.put(block, this);
    }

    public Block getHost() {
        return this.host;
    }

    public static boolean canBeInfested(BlockState blockState) {
        return BLOCKS_BY_HOST.containsKey(blockState.getBlock());
    }

    @Override
    public void handleSpecialDrops(BlockState blockState, World world, BlockPos blockPos, ItemStack itemStack) {
        super.handleSpecialDrops(blockState, world, blockPos, itemStack);
        if (!world.isClient && world.getGameRules().getBoolean(GameRules.DO_TILE_DROPS) && EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, itemStack) == 0) {
            SilverfishEntity silverfishEntity = EntityType.SILVERFISH.create(world);
            silverfishEntity.setPositionAndAngles(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, 0.0F, 0.0F);
            world.addEntity(silverfishEntity);
            silverfishEntity.animateSpawn();
        }
    }

    public static BlockState byHost(Block block) {
        return BLOCKS_BY_HOST.get(block).defaultState();
    }
}

