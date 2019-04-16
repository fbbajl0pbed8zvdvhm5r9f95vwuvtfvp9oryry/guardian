package net.minecraft.block;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.AttachFace;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.state.StateDefinition;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_2273071;
import net.minecraft.unmapped.C_3672670;
import net.minecraft.unmapped.C_5741807;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GrindstoneBlock extends FaceAttachedHorizontalFacingBlock {
    public static final VoxelShape f_3885185 = Block.block(2.0, 0.0, 6.0, 4.0, 7.0, 10.0);
    public static final VoxelShape f_9845061 = Block.block(12.0, 0.0, 6.0, 14.0, 7.0, 10.0);
    public static final VoxelShape f_2860293 = Block.block(2.0, 7.0, 5.0, 4.0, 13.0, 11.0);
    public static final VoxelShape f_2977057 = Block.block(12.0, 7.0, 5.0, 14.0, 13.0, 11.0);
    public static final VoxelShape f_4190900 = VoxelShapes.or(f_3885185, f_2860293);
    public static final VoxelShape f_1832505 = VoxelShapes.or(f_9845061, f_2977057);
    public static final VoxelShape f_9743116 = VoxelShapes.or(f_4190900, f_1832505);
    public static final VoxelShape f_6231093 = VoxelShapes.or(f_9743116, Block.block(4.0, 4.0, 2.0, 12.0, 16.0, 14.0));
    public static final VoxelShape f_0365498 = Block.block(6.0, 0.0, 2.0, 10.0, 7.0, 4.0);
    public static final VoxelShape f_2979844 = Block.block(6.0, 0.0, 12.0, 10.0, 7.0, 14.0);
    public static final VoxelShape f_4228439 = Block.block(5.0, 7.0, 2.0, 11.0, 13.0, 4.0);
    public static final VoxelShape f_0550782 = Block.block(5.0, 7.0, 12.0, 11.0, 13.0, 14.0);
    public static final VoxelShape f_1446706 = VoxelShapes.or(f_0365498, f_4228439);
    public static final VoxelShape f_9053381 = VoxelShapes.or(f_2979844, f_0550782);
    public static final VoxelShape f_8514044 = VoxelShapes.or(f_1446706, f_9053381);
    public static final VoxelShape f_9554371 = VoxelShapes.or(f_8514044, Block.block(2.0, 4.0, 4.0, 14.0, 16.0, 12.0));
    public static final VoxelShape f_0893151 = Block.block(2.0, 6.0, 0.0, 4.0, 10.0, 7.0);
    public static final VoxelShape f_4779795 = Block.block(12.0, 6.0, 0.0, 14.0, 10.0, 7.0);
    public static final VoxelShape f_4423163 = Block.block(2.0, 5.0, 7.0, 4.0, 11.0, 13.0);
    public static final VoxelShape f_9170790 = Block.block(12.0, 5.0, 7.0, 14.0, 11.0, 13.0);
    public static final VoxelShape f_1292715 = VoxelShapes.or(f_0893151, f_4423163);
    public static final VoxelShape f_4736902 = VoxelShapes.or(f_4779795, f_9170790);
    public static final VoxelShape f_4375527 = VoxelShapes.or(f_1292715, f_4736902);
    public static final VoxelShape f_2202478 = VoxelShapes.or(f_4375527, Block.block(4.0, 2.0, 4.0, 12.0, 14.0, 16.0));
    public static final VoxelShape f_7411532 = Block.block(2.0, 6.0, 7.0, 4.0, 10.0, 16.0);
    public static final VoxelShape f_8940253 = Block.block(12.0, 6.0, 7.0, 14.0, 10.0, 16.0);
    public static final VoxelShape f_9705763 = Block.block(2.0, 5.0, 3.0, 4.0, 11.0, 9.0);
    public static final VoxelShape f_7705151 = Block.block(12.0, 5.0, 3.0, 14.0, 11.0, 9.0);
    public static final VoxelShape f_7298141 = VoxelShapes.or(f_7411532, f_9705763);
    public static final VoxelShape f_5825856 = VoxelShapes.or(f_8940253, f_7705151);
    public static final VoxelShape f_2945711 = VoxelShapes.or(f_7298141, f_5825856);
    public static final VoxelShape f_5728655 = VoxelShapes.or(f_2945711, Block.block(4.0, 2.0, 0.0, 12.0, 14.0, 12.0));
    public static final VoxelShape f_4259165 = Block.block(7.0, 6.0, 2.0, 16.0, 10.0, 4.0);
    public static final VoxelShape f_6274656 = Block.block(7.0, 6.0, 12.0, 16.0, 10.0, 14.0);
    public static final VoxelShape f_9881793 = Block.block(3.0, 5.0, 2.0, 9.0, 11.0, 4.0);
    public static final VoxelShape f_0527410 = Block.block(3.0, 5.0, 12.0, 9.0, 11.0, 14.0);
    public static final VoxelShape f_4316295 = VoxelShapes.or(f_4259165, f_9881793);
    public static final VoxelShape f_9926128 = VoxelShapes.or(f_6274656, f_0527410);
    public static final VoxelShape f_7962717 = VoxelShapes.or(f_4316295, f_9926128);
    public static final VoxelShape f_9407328 = VoxelShapes.or(f_7962717, Block.block(0.0, 2.0, 4.0, 12.0, 14.0, 12.0));
    public static final VoxelShape f_1594326 = Block.block(0.0, 6.0, 2.0, 9.0, 10.0, 4.0);
    public static final VoxelShape f_9089350 = Block.block(0.0, 6.0, 12.0, 9.0, 10.0, 14.0);
    public static final VoxelShape f_0102747 = Block.block(7.0, 5.0, 2.0, 13.0, 11.0, 4.0);
    public static final VoxelShape f_8244618 = Block.block(7.0, 5.0, 12.0, 13.0, 11.0, 14.0);
    public static final VoxelShape f_4268074 = VoxelShapes.or(f_1594326, f_0102747);
    public static final VoxelShape f_3179986 = VoxelShapes.or(f_9089350, f_8244618);
    public static final VoxelShape f_3294864 = VoxelShapes.or(f_4268074, f_3179986);
    public static final VoxelShape f_9887601 = VoxelShapes.or(f_3294864, Block.block(4.0, 2.0, 4.0, 16.0, 14.0, 12.0));
    public static final VoxelShape f_4405445 = Block.block(2.0, 9.0, 6.0, 4.0, 16.0, 10.0);
    public static final VoxelShape f_5036329 = Block.block(12.0, 9.0, 6.0, 14.0, 16.0, 10.0);
    public static final VoxelShape f_0898692 = Block.block(2.0, 3.0, 5.0, 4.0, 9.0, 11.0);
    public static final VoxelShape f_8644791 = Block.block(12.0, 3.0, 5.0, 14.0, 9.0, 11.0);
    public static final VoxelShape f_4326058 = VoxelShapes.or(f_4405445, f_0898692);
    public static final VoxelShape f_2696446 = VoxelShapes.or(f_5036329, f_8644791);
    public static final VoxelShape f_2837167 = VoxelShapes.or(f_4326058, f_2696446);
    public static final VoxelShape f_5951947 = VoxelShapes.or(f_2837167, Block.block(4.0, 0.0, 2.0, 12.0, 12.0, 14.0));
    public static final VoxelShape f_6544053 = Block.block(6.0, 9.0, 2.0, 10.0, 16.0, 4.0);
    public static final VoxelShape f_8198411 = Block.block(6.0, 9.0, 12.0, 10.0, 16.0, 14.0);
    public static final VoxelShape f_7734240 = Block.block(5.0, 3.0, 2.0, 11.0, 9.0, 4.0);
    public static final VoxelShape f_1585934 = Block.block(5.0, 3.0, 12.0, 11.0, 9.0, 14.0);
    public static final VoxelShape f_0009267 = VoxelShapes.or(f_6544053, f_7734240);
    public static final VoxelShape f_2125051 = VoxelShapes.or(f_8198411, f_1585934);
    public static final VoxelShape f_8796495 = VoxelShapes.or(f_0009267, f_2125051);
    public static final VoxelShape f_9572016 = VoxelShapes.or(f_8796495, Block.block(2.0, 0.0, 4.0, 14.0, 12.0, 12.0));
    private static final TranslatableText f_0459927 = new TranslatableText("container.grindstone_title");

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
                    return f_9554371;
                }

                return f_6231093;
            case WALL:
                if (direction == Direction.NORTH) {
                    return f_5728655;
                } else if (direction == Direction.SOUTH) {
                    return f_2202478;
                } else {
                    if (direction == Direction.EAST) {
                        return f_9887601;
                    }

                    return f_9407328;
                }
            case CEILING:
                if (direction != Direction.NORTH && direction != Direction.SOUTH) {
                    return f_9572016;
                }

                return f_5951947;
            default:
                return f_9554371;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return this.getShape(blockState);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return this.getShape(blockState);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        playerEntity.m_4386806(blockState.m_6834596(world, blockPos));
        return true;
    }

    @Override
    public NamedMenuProvider m_3798062(BlockState blockState, World world, BlockPos blockPos) {
        return new EmptyMenuProvider((i, playerInventory, playerEntity) -> new C_5741807(i, playerInventory, C_3672670.m_4648850(world, blockPos)), f_0459927);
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

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

