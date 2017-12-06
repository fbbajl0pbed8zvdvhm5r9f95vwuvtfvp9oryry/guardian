package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilBlock extends FallingBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private static final VoxelShape BASE_SHAPE = VoxelShapes.block(0.125, 0.0, 0.125, 0.875, 0.25, 0.875);
    private static final VoxelShape LEG_1_SHAPE_X = VoxelShapes.block(0.1875, 0.25, 0.25, 0.8125, 0.3125, 0.75);
    private static final VoxelShape LEG_2_SHAPE_X = VoxelShapes.block(0.25, 0.3125, 0.375, 0.75, 0.625, 0.625);
    private static final VoxelShape TOP_SHAPE_X = VoxelShapes.block(0.0, 0.625, 0.1875, 1.0, 1.0, 0.8125);
    private static final VoxelShape LEG_1_SHAPE_Z = VoxelShapes.block(0.25, 0.25, 0.1875, 0.75, 0.3125, 0.8125);
    private static final VoxelShape LEG_2_SHAPE_Z = VoxelShapes.block(0.375, 0.3125, 0.25, 0.625, 0.625, 0.75);
    private static final VoxelShape TOP_SHAPE_Z = VoxelShapes.block(0.1875, 0.625, 0.0, 0.8125, 1.0, 1.0);
    private static final VoxelShape SHAPE_X = VoxelShapes.or(BASE_SHAPE, VoxelShapes.or(LEG_1_SHAPE_X, VoxelShapes.or(LEG_2_SHAPE_X, TOP_SHAPE_X)));
    private static final VoxelShape SHAPE_Z = VoxelShapes.or(BASE_SHAPE, VoxelShapes.or(LEG_1_SHAPE_Z, VoxelShapes.or(LEG_2_SHAPE_Z, TOP_SHAPE_Z)));
    private static final Logger LOGGER = LogManager.getLogger();

    public AnvilBlock() {
        super(Material.ANVIL, MapColor.IRON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().clockwiseY());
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
            playerEntity.openMenu(new AnvilBlock.MenuProvider(world, blockPos));
        }

        return true;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        return direction.getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    protected void beforeStartFalling(FallingBlockEntity fallingBlockEntity) {
        fallingBlockEntity.setHurtingEntities(true);
    }

    @Override
    public void land(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        world.doEvent(1031, blockPos, 0);
    }

    @Override
    public void pop(World world, BlockPos blockPos) {
        world.doEvent(1029, blockPos, 0);
    }

    @Nullable
    public static BlockState damage(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block == Blocks.ANVIL) {
            return Blocks.CHIPPED_ANVIL.defaultState().set(FACING, blockState.get(FACING));
        } else {
            return block == Blocks.CHIPPED_ANVIL ? Blocks.DAMAGED_ANVIL.defaultState().set(FACING, blockState.get(FACING)) : null;
        }
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    public static class MenuProvider implements net.minecraft.inventory.menu.MenuProvider {
        private final World world;
        private final BlockPos pos;

        public MenuProvider(World world, BlockPos blockPos) {
            this.world = world;
            this.pos = blockPos;
        }

        @Override
        public String getName() {
            return "anvil";
        }

        @Override
        public boolean hasCustomName() {
            return false;
        }

        @Override
        public Text getDisplayName() {
            return new TranslatableText(Blocks.ANVIL.getTranslationKey());
        }

        @Override
        public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
            return new AnvilMenu(playerInventory, this.world, this.pos, playerEntity);
        }

        @Override
        public String getMenuType() {
            return "minecraft:anvil";
        }
    }
}

