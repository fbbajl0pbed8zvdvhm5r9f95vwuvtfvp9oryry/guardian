package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DaylightDetectorBlock extends BlockWithBlockEntity {
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.375, 1.0);
    private final boolean inverted;

    public DaylightDetectorBlock(boolean bl) {
        super(Material.WOOD);
        this.inverted = bl;
        this.setDefaultState(this.stateDefinition.any().set(POWER, 0));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setStrength(0.2F);
        this.setSounds(BlockSounds.WOOD);
        this.setKey("daylightDetector");
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWER);
    }

    public void updateOutputState(World world, BlockPos blockPos) {
        if (world.dimension.hasSkyLight()) {
            BlockState blockState = world.getBlockState(blockPos);
            int i = world.getLight(LightType.SKY, blockPos) - world.getAmbientDarkness();
            float f = world.getSunAngle(1.0F);
            if (this.inverted) {
                i = 15 - i;
            }

            if (i > 0 && !this.inverted) {
                float g = f < (float) Math.PI ? 0.0F : (float) (Math.PI * 2);
                f += (g - f) * 0.2F;
                i = Math.round(i * MathHelper.cos(f));
            }

            i = MathHelper.clamp(i, 0, 15);
            if (blockState.get(POWER) != i) {
                world.setBlockState(blockPos, blockState.set(POWER, i), 3);
            }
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
        if (playerEntity.canModifyWorld()) {
            if (world.isClient) {
                return true;
            }

            if (this.inverted) {
                world.setBlockState(blockPos, Blocks.DAYLIGHT_DETECTOR.defaultState().set(POWER, blockState.get(POWER)), 4);
                Blocks.DAYLIGHT_DETECTOR.updateOutputState(world, blockPos);
            } else {
                world.setBlockState(blockPos, Blocks.INVERTED_DAYLIGHT_DETECTOR.defaultState().set(POWER, blockState.get(POWER)), 4);
                Blocks.INVERTED_DAYLIGHT_DETECTOR.updateOutputState(world, blockPos);
            }

            return true;
        } else {
            return super.use(world, blockPos, blockState, playerEntity, interactionHand, direction, f, g, h);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.DAYLIGHT_DETECTOR);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.DAYLIGHT_DETECTOR);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new DaylightDetectorBlockEntity();
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(POWER, i);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(POWER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWER);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (!this.inverted) {
            super.addToCreativeMenu(item, creativeModeTab, defaultedList);
        }
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

