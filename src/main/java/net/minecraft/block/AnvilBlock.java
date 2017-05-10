package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilBlock extends FallingBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final IntegerProperty DAMAGE = IntegerProperty.of("damage", 0, 2);
    protected static final Box SHAPE_X = new Box(0.0, 0.0, 0.125, 1.0, 1.0, 0.875);
    protected static final Box SHAPE_Z = new Box(0.125, 0.0, 0.0, 0.875, 1.0, 1.0);
    protected static final Logger LOGGER = LogManager.getLogger();

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(DAMAGE, 0));
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        Direction direction2 = livingEntity.getHorizontalFacing().clockwiseY();

        try {
            return super.getPlacementState(world, blockPos, direction, f, g, h, i, livingEntity).set(FACING, direction2).set(DAMAGE, i >> 2);
        } catch (IllegalArgumentException illegalArgumentException) {
            if (!world.isClient) {
                LOGGER.warn(String.format("Invalid damage property for anvil at %s. Found %d, must be in [0, 1, 2]", blockPos, i >> 2));
                if (livingEntity instanceof PlayerEntity) {
                    livingEntity.sendMessage(new TranslatableText("Invalid damage property. Please pick in [0, 1, 2]"));
                }
            }

            return super.getPlacementState(world, blockPos, direction, f, g, h, 0, livingEntity).set(FACING, direction2).set(DAMAGE, 0);
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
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
    public int getDropItemMetadata(BlockState blockState) {
        return blockState.get(DAMAGE);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        return direction.getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(item));
        defaultedList.add(new ItemStack(item, 1, 1));
        defaultedList.add(new ItemStack(item, 1, 2));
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

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i & 3)).set(DAMAGE, (i & 15) >> 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        return i | blockState.get(DAMAGE) << 2;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, DAMAGE);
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
            return new TranslatableText(Blocks.ANVIL.getTranslationKey() + ".name");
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

