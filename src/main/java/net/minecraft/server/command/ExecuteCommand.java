package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.AxesArgument;
import net.minecraft.command.argument.BlockArgument;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.ObjectiveArgument;
import net.minecraft.command.argument.ScoreHolderArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class ExecuteCommand {
    private static final ParameterizedCommandExceptionType TOO_MANY_BLOCKS_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.execute.blocks.toobig", "Too many blocks in the specified area (maximum ${max}, specified ${count})", "max", "count"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register(
            CommandManager.literal("execute").requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
        );
        commandDispatcher.register(
            CommandManager.literal("execute")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(CommandManager.literal("run").redirect(commandDispatcher.getRoot()))
                .then(addConditionals(literalCommandNode, CommandManager.literal("if"), true))
                .then(addConditionals(literalCommandNode, CommandManager.literal("unless"), false))
                .then(
                    CommandManager.literal("as")
                        .then(CommandManager.argument("targets", EntityArgument.entities()).redirect(literalCommandNode, commandContext -> {
                            List<CommandSourceStack> list = Lists.newArrayList();

                            for (Entity entity : EntityArgument.getEntities(commandContext, "targets")) {
                                list.add(commandContext.getSource().withEntity(entity));
                            }

                            return list;
                        }))
                )
                .then(
                    CommandManager.literal("at")
                        .then(CommandManager.argument("targets", EntityArgument.entities()).redirect(literalCommandNode, commandContext -> {
                            List<CommandSourceStack> list = Lists.newArrayList();

                            for (Entity entity : EntityArgument.getEntities(commandContext, "targets")) {
                                list.add(commandContext.getSource().withPos(commandContext.getSource().getWorld(), entity.getSourcePos()));
                            }

                            return list;
                        }))
                )
                .then(
                    CommandManager.literal("store")
                        .then(
                            CommandManager.literal("result")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .redirect(
                                                    literalCommandNode,
                                                    commandContext -> storeValue(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNames(commandContext, "targets"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective"),
                                                        true
                                                    )
                                                )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("success")
                                .then(
                                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                                        .then(
                                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                                .redirect(
                                                    literalCommandNode,
                                                    commandContext -> storeValue(
                                                        commandContext.getSource(),
                                                        ScoreHolderArgument.getNames(commandContext, "targets"),
                                                        ObjectiveArgument.getObjective(commandContext, "objective"),
                                                        false
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("offset")
                        .then(
                            CommandManager.argument("pos", Vec3dArgument.vec3d())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> Collections.singleton(
                                        commandContext.getSource()
                                            .withPos(commandContext.getSource().getWorld(), Vec3dArgument.getVec3d(commandContext, "pos"))
                                    )
                                )
                        )
                )
                .then(
                    CommandManager.literal("align")
                        .then(
                            CommandManager.argument("axes", AxesArgument.axes())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> Collections.singleton(
                                        commandContext.getSource()
                                            .withPos(
                                                commandContext.getSource().getWorld(),
                                                commandContext.getSource().getPos().align(AxesArgument.getAxes(commandContext, "axes"))
                                            )
                                    )
                                )
                        )
                )
        );
    }

    private static Collection<CommandSourceStack> storeValue(
        CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective, boolean bl
    ) {
        Scoreboard scoreboard = commandSourceStack.getWorld().getScoreboard();
        List<CommandSourceStack> list = Lists.newArrayList();

        for (String string : collection) {
            list.add(commandSourceStack.withCallback((commandContext, bl2, i) -> {
                ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
                if (bl) {
                    scoreboardScore.set(i);
                } else {
                    scoreboardScore.set(bl2 ? 1 : 0);
                }
            }));
        }

        return list;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditionals(
        CommandNode<CommandSourceStack> commandNode, LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder, boolean bl
    ) {
        return literalArgumentBuilder.then(
                CommandManager.literal("block")
                    .then(
                        CommandManager.argument("pos", BlockPosArgument.blockPos())
                            .then(
                                CommandManager.argument("block", BlockArgument.block())
                                    .redirect(
                                        commandNode,
                                        commandContext -> getSourceOrEmptyForConditionFork(
                                            commandContext,
                                            bl,
                                            BlockArgument.getBlock(commandContext, "block")
                                                .m_22988025(commandContext.getSource().getWorld(), BlockPosArgument.getLoadedBlockPos(commandContext, "pos"))
                                        )
                                    )
                            )
                    )
            )
            .then(
                CommandManager.literal("score")
                    .then(
                        CommandManager.argument("target", ScoreHolderArgument.scoreHolder())
                            .then(
                                CommandManager.argument("targetObjective", ObjectiveArgument.objective())
                                    .then(
                                        CommandManager.literal("=")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .then(
                                                        CommandManager.argument("sourceObjective", ObjectiveArgument.objective())
                                                            .redirect(commandNode, commandContext -> testScoreCondition(commandContext, bl, Integer::equals))
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("<")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .then(
                                                        CommandManager.argument("sourceObjective", ObjectiveArgument.objective())
                                                            .redirect(
                                                                commandNode,
                                                                commandContext -> testScoreCondition(
                                                                    commandContext, bl, (integer, integer2) -> integer < integer2
                                                                )
                                                            )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("<=")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .then(
                                                        CommandManager.argument("sourceObjective", ObjectiveArgument.objective())
                                                            .redirect(
                                                                commandNode,
                                                                commandContext -> testScoreCondition(
                                                                    commandContext, bl, (integer, integer2) -> integer <= integer2
                                                                )
                                                            )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal(">")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .then(
                                                        CommandManager.argument("sourceObjective", ObjectiveArgument.objective())
                                                            .redirect(
                                                                commandNode,
                                                                commandContext -> testScoreCondition(
                                                                    commandContext, bl, (integer, integer2) -> integer > integer2
                                                                )
                                                            )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal(">=")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .then(
                                                        CommandManager.argument("sourceObjective", ObjectiveArgument.objective())
                                                            .redirect(
                                                                commandNode,
                                                                commandContext -> testScoreCondition(
                                                                    commandContext, bl, (integer, integer2) -> integer >= integer2
                                                                )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            )
            .then(
                CommandManager.literal("blocks")
                    .then(
                        CommandManager.argument("start", BlockPosArgument.blockPos())
                            .then(
                                CommandManager.argument("end", BlockPosArgument.blockPos())
                                    .then(
                                        CommandManager.argument("destination", BlockPosArgument.blockPos())
                                            .then(
                                                CommandManager.literal("all")
                                                    .redirect(
                                                        commandNode,
                                                        commandContext -> getSourceOrEmptyForConditionFork(
                                                            commandContext,
                                                            bl,
                                                            testBlocksCondition(
                                                                commandContext.getSource().getWorld(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "start"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                false
                                                            )
                                                        )
                                                    )
                                            )
                                            .then(
                                                CommandManager.literal("masked")
                                                    .redirect(
                                                        commandNode,
                                                        commandContext -> getSourceOrEmptyForConditionFork(
                                                            commandContext,
                                                            bl,
                                                            testBlocksCondition(
                                                                commandContext.getSource().getWorld(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "start"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
                                                                true
                                                            )
                                                        )
                                                    )
                                            )
                                    )
                            )
                    )
            )
            .then(
                CommandManager.literal("entity")
                    .then(
                        CommandManager.argument("entities", EntityArgument.entities())
                            .redirect(
                                commandNode,
                                commandContext -> getSourceOrEmptyForConditionFork(
                                    commandContext, bl, !EntityArgument.getEntities(commandContext, "entities").isEmpty()
                                )
                            )
                    )
            );
    }

    private static Collection<CommandSourceStack> testScoreCondition(
        CommandContext<CommandSourceStack> commandContext, boolean bl, BiPredicate<Integer, Integer> biPredicate
    ) throws CommandSyntaxException {
        Scoreboard scoreboard = commandContext.getSource().getWorld().getScoreboard();
        ScoreboardScore scoreboardScore = scoreboard.getScore(
            ScoreHolderArgument.getName(commandContext, "target"), ObjectiveArgument.getObjective(commandContext, "targetObjective")
        );
        ScoreboardScore scoreboardScore2 = scoreboard.getScore(
            ScoreHolderArgument.getName(commandContext, "source"), ObjectiveArgument.getObjective(commandContext, "sourceObjective")
        );
        return getSourceOrEmptyForConditionFork(commandContext, bl, biPredicate.test(scoreboardScore.get(), scoreboardScore2.get()));
    }

    private static Collection<CommandSourceStack> getSourceOrEmptyForConditionFork(CommandContext<CommandSourceStack> commandContext, boolean bl, boolean bl2) {
        return bl2 == bl ? Collections.singleton(commandContext.getSource()) : Collections.emptyList();
    }

    private static boolean testBlocksCondition(ServerWorld serverWorld, BlockPos blockPos, BlockPos blockPos2, BlockPos blockPos3, boolean bl) throws CommandSyntaxException {
        StructureBox structureBox = new StructureBox(blockPos, blockPos2);
        StructureBox structureBox2 = new StructureBox(blockPos3, blockPos3.add(structureBox.getDiagonal()));
        BlockPos blockPos4 = new BlockPos(
            structureBox2.minX - structureBox.minX, structureBox2.minY - structureBox.minY, structureBox2.minZ - structureBox.minZ
        );
        int i = structureBox.getSpanX() * structureBox.getSpanY() * structureBox.getSpanZ();
        if (i >= 32768) {
            throw TOO_MANY_BLOCKS_EXCEPTION.create(32768, i);
        }

        for (int j = structureBox.minZ; j <= structureBox.maxZ; j++) {
            for (int k = structureBox.minY; k <= structureBox.maxY; k++) {
                for (int l = structureBox.minX; l <= structureBox.maxX; l++) {
                    BlockPos blockPos5 = new BlockPos(l, k, j);
                    BlockPos blockPos6 = blockPos5.add(blockPos4);
                    BlockState blockState = serverWorld.getBlockState(blockPos5);
                    if (!bl || blockState.getBlock() != Blocks.AIR) {
                        if (blockState != serverWorld.getBlockState(blockPos6)) {
                            return false;
                        }

                        BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos5);
                        BlockEntity blockEntity2 = serverWorld.getBlockEntity(blockPos6);
                        if (blockEntity != null) {
                            if (blockEntity2 == null) {
                                return false;
                            }

                            NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
                            nbtCompound.remove("x");
                            nbtCompound.remove("y");
                            nbtCompound.remove("z");
                            NbtCompound nbtCompound2 = blockEntity2.writeNbt(new NbtCompound());
                            nbtCompound2.remove("x");
                            nbtCompound2.remove("y");
                            nbtCompound2.remove("z");
                            if (!nbtCompound.equals(nbtCompound2)) {
                                return false;
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

