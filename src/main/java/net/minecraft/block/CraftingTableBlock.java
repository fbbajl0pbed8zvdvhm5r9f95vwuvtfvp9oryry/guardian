package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_69568211;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    private static final Text f_68197971 = new TranslatableText("container.crafting");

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
        playerEntity.m_82890790(blockState.m_35083504(world, blockPos));
        playerEntity.incrementStat(Stats.CRAFTING_TABLE_INTERACTIONS);
        return true;
    }

    @Override
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        return new EmptyMenuProvider(
            (i, playerInventory, playerEntity) -> new CraftingTableMenu(i, playerInventory, C_69568211.m_63963117(world, blockPos)), f_68197971
        );
    }
}

