package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.StringUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CommandBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = FacingBlock.FACING;
    public static final BooleanProperty CONDITIONAL = BooleanProperty.of("conditional");

    public CommandBlock(MapColor mapColor) {
        super(Material.IRON, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(CONDITIONAL, false));
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        CommandBlockBlockEntity commandBlockBlockEntity = new CommandBlockBlockEntity();
        commandBlockBlockEntity.setAuto(this == Blocks.CHAIN_COMMAND_BLOCK);
        return commandBlockBlockEntity;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof CommandBlockBlockEntity) {
                CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
                boolean bl = world.hasNeighborSignal(blockPos);
                boolean bl2 = commandBlockBlockEntity.isPowered();
                boolean bl3 = commandBlockBlockEntity.isAuto();
                if (bl && !bl2) {
                    commandBlockBlockEntity.setPowered(true);
                    if (commandBlockBlockEntity.getMode() != CommandBlockBlockEntity.Mode.SEQUENCE && !bl3) {
                        boolean bl4 = !commandBlockBlockEntity.isConditional() || this.isConditionMet(world, blockPos, blockState);
                        commandBlockBlockEntity.markConditionMet(bl4);
                        world.scheduleTick(blockPos, this, this.getTickRate(world));
                        if (bl4) {
                            this.runChain(world, blockPos);
                        }
                    }
                } else if (!bl && bl2) {
                    commandBlockBlockEntity.setPowered(false);
                }
            }
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof CommandBlockBlockEntity) {
                CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
                CommandExecutor commandExecutor = commandBlockBlockEntity.getCommandExecutor();
                boolean bl = !StringUtils.isStringEmpty(commandExecutor.getCommand());
                CommandBlockBlockEntity.Mode mode = commandBlockBlockEntity.getMode();
                boolean bl2 = !commandBlockBlockEntity.isConditional() || this.isConditionMet(world, blockPos, blockState);
                boolean bl3 = commandBlockBlockEntity.wasConditionMet();
                boolean bl4 = false;
                if (mode != CommandBlockBlockEntity.Mode.SEQUENCE && bl3 && bl) {
                    commandExecutor.run(world);
                    bl4 = true;
                }

                if (commandBlockBlockEntity.isPowered() || commandBlockBlockEntity.isAuto()) {
                    if (mode == CommandBlockBlockEntity.Mode.SEQUENCE && bl2 && bl) {
                        commandExecutor.run(world);
                        bl4 = true;
                    }

                    if (mode == CommandBlockBlockEntity.Mode.AUTO) {
                        world.scheduleTick(blockPos, this, this.getTickRate(world));
                        if (bl2) {
                            this.runChain(world, blockPos);
                        }
                    }
                }

                if (!bl4) {
                    commandExecutor.setSuccessCount(0);
                }

                commandBlockBlockEntity.markConditionMet(bl2);
                world.updateNeighborComparators(blockPos, this);
            }
        }
    }

    public boolean isConditionMet(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        BlockEntity blockEntity = world.getBlockEntity(blockPos.offset(direction.getOpposite()));
        return blockEntity instanceof CommandBlockBlockEntity && ((CommandBlockBlockEntity)blockEntity).getCommandExecutor().getSuccessCount() > 0;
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
        if (blockEntity instanceof CommandBlockBlockEntity) {
            if (!playerEntity.abilities.creativeMode) {
                return false;
            }

            playerEntity.openCommandBlockMenu((CommandBlockBlockEntity)blockEntity);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof CommandBlockBlockEntity ? ((CommandBlockBlockEntity)blockEntity).getCommandExecutor().getSuccessCount() : 0;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof CommandBlockBlockEntity) {
            CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
            CommandExecutor commandExecutor = commandBlockBlockEntity.getCommandExecutor();
            if (itemStack.hasCustomHoverName()) {
                commandExecutor.setName(itemStack.getHoverName());
            }

            if (!world.isClient) {
                NbtCompound nbtCompound = itemStack.getNbt();
                if (nbtCompound == null || !nbtCompound.contains("BlockEntityTag", 10)) {
                    commandExecutor.setTrackOutput(world.getGameRules().getBoolean("sendCommandFeedback"));
                    commandBlockBlockEntity.setAuto(this == Blocks.CHAIN_COMMAND_BLOCK);
                }

                if (commandBlockBlockEntity.getMode() == CommandBlockBlockEntity.Mode.SEQUENCE) {
                    boolean bl = world.hasNeighborSignal(blockPos);
                    commandBlockBlockEntity.setPowered(bl);
                }
            }
        }
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateForRendering(BlockState blockState) {
        return this.defaultState().set(FACING, Direction.UP).set(CONDITIONAL, false);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byId(i & 7)).set(CONDITIONAL, (i & 8) != 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId() | (blockState.get(CONDITIONAL) ? 8 : 0);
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, CONDITIONAL);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, PistonBaseBlock.getFacingForPlacement(world, blockPos, livingEntity)).set(CONDITIONAL, false);
    }

    public void runChain(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.COMMAND_BLOCK || blockState.getBlock() == Blocks.REPEATING_COMMAND_BLOCK) {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
            mutable.m_54531644(blockState.get(FACING));

            for (BlockEntity blockEntity = world.getBlockEntity(mutable);
                blockEntity instanceof CommandBlockBlockEntity;
                blockEntity = world.getBlockEntity(mutable)
            ) {
                CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
                if (commandBlockBlockEntity.getMode() != CommandBlockBlockEntity.Mode.SEQUENCE) {
                    break;
                }

                BlockState blockState2 = world.getBlockState(mutable);
                Block block = blockState2.getBlock();
                if (block != Blocks.CHAIN_COMMAND_BLOCK || world.hasScheduledTick(mutable, block)) {
                    break;
                }

                world.scheduleTick(new BlockPos(mutable), block, this.getTickRate(world));
                mutable.m_54531644(blockState2.get(FACING));
            }
        }
    }
}

