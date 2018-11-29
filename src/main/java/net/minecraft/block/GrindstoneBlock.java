package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.AttachFace;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.state.StateDefinition;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_05234102;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrindstoneBlock extends FaceAttachedHorizontalFacingBlock {
    public static final VoxelShape f_29472813 = Block.block(2.0, 0.0, 6.0, 4.0, 7.0, 10.0);
    public static final VoxelShape f_03971779 = Block.block(12.0, 0.0, 6.0, 14.0, 7.0, 10.0);
    public static final VoxelShape f_69399954 = Block.block(2.0, 7.0, 5.0, 4.0, 13.0, 11.0);
    public static final VoxelShape f_91352919 = Block.block(12.0, 7.0, 5.0, 14.0, 13.0, 11.0);
    public static final VoxelShape f_95479321 = VoxelShapes.or(f_29472813, f_69399954);
    public static final VoxelShape f_10771108 = VoxelShapes.or(f_03971779, f_91352919);
    public static final VoxelShape f_08740466 = VoxelShapes.or(f_95479321, f_10771108);
    public static final VoxelShape f_28485337 = VoxelShapes.or(f_08740466, Block.block(4.0, 4.0, 2.0, 12.0, 16.0, 14.0));
    public static final VoxelShape f_29474155 = Block.block(6.0, 0.0, 2.0, 10.0, 7.0, 4.0);
    public static final VoxelShape f_22277708 = Block.block(6.0, 0.0, 12.0, 10.0, 7.0, 14.0);
    public static final VoxelShape f_91111373 = Block.block(5.0, 7.0, 2.0, 11.0, 13.0, 4.0);
    public static final VoxelShape f_98796761 = Block.block(5.0, 7.0, 12.0, 11.0, 13.0, 14.0);
    public static final VoxelShape f_39873495 = VoxelShapes.or(f_29474155, f_91111373);
    public static final VoxelShape f_04455166 = VoxelShapes.or(f_22277708, f_98796761);
    public static final VoxelShape f_78168648 = VoxelShapes.or(f_39873495, f_04455166);
    public static final VoxelShape f_27829787 = VoxelShapes.or(f_78168648, Block.block(2.0, 4.0, 4.0, 14.0, 16.0, 12.0));
    public static final VoxelShape f_89155623 = Block.block(2.0, 6.0, 0.0, 4.0, 10.0, 7.0);
    public static final VoxelShape f_44610657 = Block.block(12.0, 6.0, 0.0, 14.0, 10.0, 7.0);
    public static final VoxelShape f_95130379 = Block.block(2.0, 5.0, 7.0, 4.0, 11.0, 13.0);
    public static final VoxelShape f_53752980 = Block.block(12.0, 5.0, 7.0, 14.0, 11.0, 13.0);
    public static final VoxelShape f_15578137 = VoxelShapes.or(f_89155623, f_95130379);
    public static final VoxelShape f_00034625 = VoxelShapes.or(f_44610657, f_53752980);
    public static final VoxelShape f_85340141 = VoxelShapes.or(f_15578137, f_00034625);
    public static final VoxelShape f_30104489 = VoxelShapes.or(f_85340141, Block.block(4.0, 2.0, 4.0, 12.0, 14.0, 16.0));
    public static final VoxelShape f_60111608 = Block.block(2.0, 6.0, 7.0, 4.0, 10.0, 16.0);
    public static final VoxelShape f_96193751 = Block.block(12.0, 6.0, 7.0, 14.0, 10.0, 16.0);
    public static final VoxelShape f_60372978 = Block.block(2.0, 5.0, 3.0, 4.0, 11.0, 9.0);
    public static final VoxelShape f_18308108 = Block.block(12.0, 5.0, 3.0, 14.0, 11.0, 9.0);
    public static final VoxelShape f_13377290 = VoxelShapes.or(f_60111608, f_60372978);
    public static final VoxelShape f_80017927 = VoxelShapes.or(f_96193751, f_18308108);
    public static final VoxelShape f_40073870 = VoxelShapes.or(f_13377290, f_80017927);
    public static final VoxelShape f_23150601 = VoxelShapes.or(f_40073870, Block.block(4.0, 2.0, 0.0, 12.0, 14.0, 12.0));
    public static final VoxelShape f_28766202 = Block.block(7.0, 6.0, 2.0, 16.0, 10.0, 4.0);
    public static final VoxelShape f_52293299 = Block.block(7.0, 6.0, 12.0, 16.0, 10.0, 14.0);
    public static final VoxelShape f_50880434 = Block.block(3.0, 5.0, 2.0, 9.0, 11.0, 4.0);
    public static final VoxelShape f_69648305 = Block.block(3.0, 5.0, 12.0, 9.0, 11.0, 14.0);
    public static final VoxelShape f_59824194 = VoxelShapes.or(f_28766202, f_50880434);
    public static final VoxelShape f_58428533 = VoxelShapes.or(f_52293299, f_69648305);
    public static final VoxelShape f_75714901 = VoxelShapes.or(f_59824194, f_58428533);
    public static final VoxelShape f_87734582 = VoxelShapes.or(f_75714901, Block.block(0.0, 2.0, 4.0, 12.0, 14.0, 12.0));
    public static final VoxelShape f_32420839 = Block.block(0.0, 6.0, 2.0, 9.0, 10.0, 4.0);
    public static final VoxelShape f_41404539 = Block.block(0.0, 6.0, 12.0, 9.0, 10.0, 14.0);
    public static final VoxelShape f_55164430 = Block.block(7.0, 5.0, 2.0, 13.0, 11.0, 4.0);
    public static final VoxelShape f_68600682 = Block.block(7.0, 5.0, 12.0, 13.0, 11.0, 14.0);
    public static final VoxelShape f_05223992 = VoxelShapes.or(f_32420839, f_55164430);
    public static final VoxelShape f_47583724 = VoxelShapes.or(f_41404539, f_68600682);
    public static final VoxelShape f_38994465 = VoxelShapes.or(f_05223992, f_47583724);
    public static final VoxelShape f_70951755 = VoxelShapes.or(f_38994465, Block.block(4.0, 2.0, 4.0, 16.0, 14.0, 12.0));
    public static final VoxelShape f_40200299 = Block.block(2.0, 9.0, 6.0, 4.0, 16.0, 10.0);
    public static final VoxelShape f_77365636 = Block.block(12.0, 9.0, 6.0, 14.0, 16.0, 10.0);
    public static final VoxelShape f_76210914 = Block.block(2.0, 3.0, 5.0, 4.0, 9.0, 11.0);
    public static final VoxelShape f_53973954 = Block.block(12.0, 3.0, 5.0, 14.0, 9.0, 11.0);
    public static final VoxelShape f_94340467 = VoxelShapes.or(f_40200299, f_76210914);
    public static final VoxelShape f_72518799 = VoxelShapes.or(f_77365636, f_53973954);
    public static final VoxelShape f_54414964 = VoxelShapes.or(f_94340467, f_72518799);
    public static final VoxelShape f_90438006 = VoxelShapes.or(f_54414964, Block.block(4.0, 0.0, 2.0, 12.0, 12.0, 14.0));
    public static final VoxelShape f_04132970 = Block.block(6.0, 9.0, 2.0, 10.0, 16.0, 4.0);
    public static final VoxelShape f_00960875 = Block.block(6.0, 9.0, 12.0, 10.0, 16.0, 14.0);
    public static final VoxelShape f_81512531 = Block.block(5.0, 3.0, 2.0, 11.0, 9.0, 4.0);
    public static final VoxelShape f_16109688 = Block.block(5.0, 3.0, 12.0, 11.0, 9.0, 14.0);
    public static final VoxelShape f_04787092 = VoxelShapes.or(f_04132970, f_81512531);
    public static final VoxelShape f_01322342 = VoxelShapes.or(f_00960875, f_16109688);
    public static final VoxelShape f_65767281 = VoxelShapes.or(f_04787092, f_01322342);
    public static final VoxelShape f_32992048 = VoxelShapes.or(f_65767281, Block.block(2.0, 0.0, 4.0, 14.0, 12.0, 12.0));

    protected GrindstoneBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(FACE, AttachFace.WALL));
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    private VoxelShape getShape(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        switch ((AttachFace)blockState.get(FACE)) {
            case FLOOR:
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    return f_27829787;
                }

                return f_28485337;
            case WALL:
                if (direction == Direction.NORTH) {
                    return f_23150601;
                } else if (direction == Direction.SOUTH) {
                    return f_30104489;
                } else {
                    if (direction == Direction.EAST) {
                        return f_70951755;
                    }

                    return f_87734582;
                }
            case CEILING:
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    return f_32992048;
                }

                return f_90438006;
            default:
                return f_27829787;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.getShape(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.getShape(blockState);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return true;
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
        if (!world.isClient) {
            playerEntity.openMenu(new GrindstoneBlock.C_09669294(world, blockPos));
        }

        return true;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE);
    }

    public static class C_09669294 implements MenuProvider {
        private final World f_27429436;
        private final BlockPos f_68642267;

        public C_09669294(World world, BlockPos blockPos) {
            this.f_27429436 = world;
            this.f_68642267 = blockPos;
        }

        @Override
        public Text getName() {
            return new TranslatableText(Blocks.GRINDSTONE.getTranslationKey());
        }

        @Override
        public boolean hasCustomName() {
            return false;
        }

        @Override
        public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
            return new C_05234102(playerInventory, this.f_27429436, this.f_68642267);
        }

        @Override
        public String getMenuType() {
            return "minecraft:grindstone";
        }
    }
}

