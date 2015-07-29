package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CommandBlock extends BlockWithBlockEntity {
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");

    public CommandBlock() {
        super(Material.IRON, MapColor.ORANGE);
        this.setDefaultState(this.stateDefinition.any().set(TRIGGERED, false));
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new CommandBlockBlockEntity();
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            boolean bl2 = blockState.get(TRIGGERED);
            if (bl && !bl2) {
                world.setBlockState(blockPos, blockState.set(TRIGGERED, true), 4);
                world.scheduleTick(blockPos, this, this.getTickRate(world));
            } else if (!bl && bl2) {
                world.setBlockState(blockPos, blockState.set(TRIGGERED, false), 4);
            }
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof CommandBlockBlockEntity) {
            ((CommandBlockBlockEntity)blockEntity).getCommandExecutor().run(world);
            world.updateNeighborComparators(blockPos, this);
        }
    }

    @Override
    public int getTickRate(World world) {
        return 1;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)blockEntity).getCommandExecutor().openScreen(playerEntity) : false;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)blockEntity).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof CommandBlockBlockEntity) {
            CommandExecutor commandExecutor = ((CommandBlockBlockEntity)blockEntity).getCommandExecutor();
            if (itemStack.hasCustomHoverName()) {
                commandExecutor.setName(itemStack.getHoverName());
            }

            if (!world.isClient) {
                commandExecutor.setTrackOutput(world.getGameRules().getBoolean("sendCommandFeedback"));
            }
        }
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(TRIGGERED, (i & 1) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(TRIGGERED)) {
            i |= 1;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TRIGGERED);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(TRIGGERED, false);
    }
}

