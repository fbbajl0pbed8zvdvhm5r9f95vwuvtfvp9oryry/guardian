package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.StringUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandBlock extends BlockWithBlockEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final DirectionProperty FACING = FacingBlock.FACING;
    public static final BooleanProperty CONDITIONAL = BooleanProperty.of("conditional");

    public CommandBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(CONDITIONAL, false));
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        CommandBlockBlockEntity commandBlockBlockEntity = new CommandBlockBlockEntity();
        commandBlockBlockEntity.setAuto(this == Blocks.CHAIN_COMMAND_BLOCK);
        return commandBlockBlockEntity;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof CommandBlockBlockEntity) {
                CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
                boolean bl = world.hasNeighborSignal(blockPos);
                boolean bl2 = commandBlockBlockEntity.isPowered();
                commandBlockBlockEntity.setPowered(bl);
                if (!bl2 && !commandBlockBlockEntity.isAuto() && commandBlockBlockEntity.getMode() != CommandBlockBlockEntity.Mode.SEQUENCE) {
                    if (bl) {
                        commandBlockBlockEntity.markConditionMet();
                        world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
                    }
                }
            }
        }
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof CommandBlockBlockEntity) {
                CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
                CommandExecutor commandExecutor = commandBlockBlockEntity.getCommandExecutor();
                boolean bl = !StringUtils.isStringEmpty(commandExecutor.getCommand());
                CommandBlockBlockEntity.Mode mode = commandBlockBlockEntity.getMode();
                boolean bl2 = commandBlockBlockEntity.wasConditionMet();
                if (mode == CommandBlockBlockEntity.Mode.AUTO) {
                    commandBlockBlockEntity.markConditionMet();
                    if (bl2) {
                        this.run(blockState, world, blockPos, commandExecutor, bl);
                    } else if (commandBlockBlockEntity.isConditional()) {
                        commandExecutor.setSuccessCount(0);
                    }

                    if (commandBlockBlockEntity.isPowered() || commandBlockBlockEntity.isAuto()) {
                        world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
                    }
                } else if (mode == CommandBlockBlockEntity.Mode.REDSTONE) {
                    if (bl2) {
                        this.run(blockState, world, blockPos, commandExecutor, bl);
                    } else if (commandBlockBlockEntity.isConditional()) {
                        commandExecutor.setSuccessCount(0);
                    }
                }

                world.updateNeighborComparators(blockPos, this);
            }
        }
    }

    private void run(BlockState blockState, World world, BlockPos blockPos, CommandExecutor commandExecutor, boolean bl) {
        if (bl) {
            commandExecutor.run(world);
        } else {
            commandExecutor.setSuccessCount(0);
        }

        runChain(world, blockPos, blockState.get(FACING));
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 1;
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
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof CommandBlockBlockEntity && playerEntity.canUseMasterBlocks()) {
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
                commandExecutor.setName(itemStack.getHoverName().getFormattedString());
            }

            if (!world.isClient) {
                if (itemStack.getNbt("BlockEntityTag") == null) {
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
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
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
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getNearestLookingDirection().getOpposite());
    }

    private static void runChain(World world, BlockPos blockPos, Direction direction) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
        GameRules gameRules = world.getGameRules();
        int i = gameRules.getInt("maxCommandChainLength");

        while (i-- > 0) {
            mutable.move(direction);
            BlockState blockState = world.getBlockState(mutable);
            Block block = blockState.getBlock();
            if (block != Blocks.CHAIN_COMMAND_BLOCK) {
                break;
            }

            BlockEntity blockEntity = world.getBlockEntity(mutable);
            if (!(blockEntity instanceof CommandBlockBlockEntity)) {
                break;
            }

            CommandBlockBlockEntity commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity;
            if (commandBlockBlockEntity.getMode() != CommandBlockBlockEntity.Mode.SEQUENCE) {
                break;
            }

            if (commandBlockBlockEntity.isPowered() || commandBlockBlockEntity.isAuto()) {
                CommandExecutor commandExecutor = commandBlockBlockEntity.getCommandExecutor();
                if (commandBlockBlockEntity.markConditionMet()) {
                    if (!commandExecutor.run(world)) {
                        break;
                    }

                    world.updateNeighborComparators(mutable, block);
                } else if (commandBlockBlockEntity.isConditional()) {
                    commandExecutor.setSuccessCount(0);
                }
            }

            direction = blockState.get(FACING);
        }

        if (i <= 0) {
            int j = Math.max(gameRules.getInt("maxCommandChainLength"), 0);
            LOGGER.warn("Commandblock chain tried to execure more than " + j + " steps!");
        }
    }
}

