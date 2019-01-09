package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_3672670;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    private static final Text f_7479093 = new TranslatableText("container.crafting");

    protected CraftingTableBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        playerEntity.m_4386806(blockState.m_6834596(world, blockPos));
        playerEntity.incrementStat(Stats.CRAFTING_TABLE_INTERACTIONS);
        return true;
    }

    @Override
    public NamedMenuProvider m_3798062(BlockState blockState, World world, BlockPos blockPos) {
        return new EmptyMenuProvider(
            (i, playerInventory, playerEntity) -> new CraftingTableMenu(i, playerInventory, C_3672670.m_4648850(world, blockPos)), f_7479093
        );
    }
}

