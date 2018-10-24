package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_50530478;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class LoomBlock extends HorizontalFacingBlock {
    protected LoomBlock(Block.Properties properties) {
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
        if (world.isClient) {
            return true;
        }

        playerEntity.openMenu(new LoomBlock.C_56157010(blockPos.add(0.5, 0.0, 0.5)));
        return true;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing());
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public static class C_56157010 implements MenuProvider {
        private final BlockPos f_86308903;

        public C_56157010(BlockPos blockPos) {
            this.f_86308903 = blockPos;
        }

        @Override
        public Text getName() {
            return new TranslatableText(Blocks.LOOM.getTranslationKey() + ".name");
        }

        @Override
        public boolean hasCustomName() {
            return false;
        }

        @Override
        public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
            return new C_50530478(playerInventory, this.f_86308903);
        }

        @Override
        public String getMenuType() {
            return "minecraft:loom";
        }
    }
}

