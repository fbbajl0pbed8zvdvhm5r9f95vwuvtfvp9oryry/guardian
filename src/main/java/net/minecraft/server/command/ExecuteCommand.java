package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.IntFunction;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.command.argument.AxesArgument;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.BlockPredicateArgument;
import net.minecraft.command.argument.DimensionTypeArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.command.argument.ObjectiveArgument;
import net.minecraft.command.argument.RangeArgument;
import net.minecraft.command.argument.RotationArgument;
import net.minecraft.command.argument.ScoreHolderArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtShort;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.boss.CustomBossEvent;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBox;

public class ExecuteCommand {
    private static final Dynamic2CommandExceptionType TOO_MANY_BLOCKS_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.execute.blocks.toobig", object, object2)
    );
    private static final SimpleCommandExceptionType CONDITIONAL_FAILED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.execute.conditional.fail")
    );
    private static final DynamicCommandExceptionType CONDITIONAL_FAILED_COUNT_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.execute.conditional.fail_count", object)
    );
    private static final BinaryOperator<ResultConsumer<CommandSourceStack>> CALLBACK_CHAINER = (resultConsumer, resultConsumer2) -> (commandContext, bl, i) -> {
        resultConsumer.onCommandComplete(commandContext, bl, i);
        resultConsumer2.onCommandComplete(commandContext, bl, i);
    };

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
                        .then(CommandManager.argument("targets", EntityArgument.entities()).fork(literalCommandNode, commandContext -> {
                            List<CommandSourceStack> list = Lists.newArrayList();

                            for (Entity entity : EntityArgument.getOptionalEntities(commandContext, "targets")) {
                                list.add(commandContext.getSource().withEntity(entity));
                            }

                            return list;
                        }))
                )
                .then(
                    CommandManager.literal("at")
                        .then(CommandManager.argument("targets", EntityArgument.entities()).fork(literalCommandNode, commandContext -> {
                            List<CommandSourceStack> list = Lists.newArrayList();

                            for (Entity entity : EntityArgument.getOptionalEntities(commandContext, "targets")) {
                                list.add(
                                    commandContext.getSource()
                                        .withWorld((ServerWorld)entity.world)
                                        .withPos(entity.getSourcePos())
                                        .withRotation(entity.getRotation())
                                );
                            }

                            return list;
                        }))
                )
                .then(
                    CommandManager.literal("store")
                        .then(registerStore(literalCommandNode, CommandManager.literal("result"), true))
                        .then(registerStore(literalCommandNode, CommandManager.literal("success"), false))
                )
                .then(
                    CommandManager.literal("positioned")
                        .then(
                            CommandManager.argument("pos", Vec3dArgument.vec3d())
                                .redirect(
                                    literalCommandNode, commandContext -> commandContext.getSource().withPos(Vec3dArgument.getVec3d(commandContext, "pos"))
                                )
                        )
                        .then(
                            CommandManager.literal("as")
                                .then(CommandManager.argument("targets", EntityArgument.entities()).fork(literalCommandNode, commandContext -> {
                                    List<CommandSourceStack> list = Lists.newArrayList();

                                    for (Entity entity : EntityArgument.getOptionalEntities(commandContext, "targets")) {
                                        list.add(commandContext.getSource().withPos(entity.getSourcePos()));
                                    }

                                    return list;
                                }))
                        )
                )
                .then(
                    CommandManager.literal("rotated")
                        .then(
                            CommandManager.argument("rot", RotationArgument.rotation())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> commandContext.getSource()
                                        .withRotation(RotationArgument.getRotation(commandContext, "rot").getRotation(commandContext.getSource()))
                                )
                        )
                        .then(
                            CommandManager.literal("as")
                                .then(CommandManager.argument("targets", EntityArgument.entities()).fork(literalCommandNode, commandContext -> {
                                    List<CommandSourceStack> list = Lists.newArrayList();

                                    for (Entity entity : EntityArgument.getOptionalEntities(commandContext, "targets")) {
                                        list.add(commandContext.getSource().withRotation(entity.getRotation()));
                                    }

                                    return list;
                                }))
                        )
                )
                .then(
                    CommandManager.literal("facing")
                        .then(
                            CommandManager.literal("entity")
                                .then(
                                    CommandManager.argument("targets", EntityArgument.entities())
                                        .then(CommandManager.argument("anchor", AnchorArgument.anchor()).fork(literalCommandNode, commandContext -> {
                                            List<CommandSourceStack> list = Lists.newArrayList();
                                            AnchorArgument.Anchor anchor = AnchorArgument.getAnchor(commandContext, "anchor");

                                            for (Entity entity : EntityArgument.getOptionalEntities(commandContext, "targets")) {
                                                list.add(commandContext.getSource().withFacing(entity, anchor));
                                            }

                                            return list;
                                        }))
                                )
                        )
                        .then(
                            CommandManager.argument("pos", Vec3dArgument.vec3d())
                                .redirect(
                                    literalCommandNode, commandContext -> commandContext.getSource().withFacing(Vec3dArgument.getVec3d(commandContext, "pos"))
                                )
                        )
                )
                .then(
                    CommandManager.literal("align")
                        .then(
                            CommandManager.argument("axes", AxesArgument.axes())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> commandContext.getSource()
                                        .withPos(commandContext.getSource().getPos().align(AxesArgument.getAxes(commandContext, "axes")))
                                )
                        )
                )
                .then(
                    CommandManager.literal("anchored")
                        .then(
                            CommandManager.argument("anchor", AnchorArgument.anchor())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> commandContext.getSource().withAnchor(AnchorArgument.getAnchor(commandContext, "anchor"))
                                )
                        )
                )
                .then(
                    CommandManager.literal("in")
                        .then(
                            CommandManager.argument("dimension", DimensionTypeArgument.dimension())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> commandContext.getSource()
                                        .withWorld(
                                            commandContext.getSource().getServer().getWorld(DimensionTypeArgument.getDimension(commandContext, "dimension"))
                                        )
                                )
                        )
                )
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> registerStore(
        LiteralCommandNode<CommandSourceStack> literalCommandNode, LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder, boolean bl
    ) {
        literalArgumentBuilder.then(
            CommandManager.literal("score")
                .then(
                    CommandManager.argument("targets", ScoreHolderArgument.scoreHolders())
                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                        .then(
                            CommandManager.argument("objective", ObjectiveArgument.objective())
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> storeValue(
                                        commandContext.getSource(),
                                        ScoreHolderArgument.getNamesOrDefault(commandContext, "targets"),
                                        ObjectiveArgument.getObjective(commandContext, "objective"),
                                        bl
                                    )
                                )
                        )
                )
        );
        literalArgumentBuilder.then(
            CommandManager.literal("bossbar")
                .then(
                    CommandManager.argument("id", IdentifierArgument.identifier())
                        .suggests(BossbarCommand.BOSSBAR_SUGGESTIONS)
                        .then(
                            CommandManager.literal("value")
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> storeValue(commandContext.getSource(), BossbarCommand.getBossbar(commandContext), true, bl)
                                )
                        )
                        .then(
                            CommandManager.literal("max")
                                .redirect(
                                    literalCommandNode,
                                    commandContext -> storeValue(commandContext.getSource(), BossbarCommand.getBossbar(commandContext), false, bl)
                                )
                        )
                )
        );

        for (DataCommand.DataSource dataSource : DataCommand.f_65499145) {
            dataSource.wrap(
                literalArgumentBuilder,
                argumentBuilder -> argumentBuilder.then(
                    CommandManager.argument("path", NbtPathArgument.nbtPath())
                        .then(
                            CommandManager.literal("int")
                                .then(
                                    CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            literalCommandNode,
                                            commandContext -> storeData(
                                                commandContext.getSource(),
                                                dataSource.get(commandContext),
                                                NbtPathArgument.getNbtPath(commandContext, "path"),
                                                i -> new NbtInt((int)(i * DoubleArgumentType.getDouble(commandContext, "scale"))),
                                                bl
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("float")
                                .then(
                                    CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            literalCommandNode,
                                            commandContext -> storeData(
                                                commandContext.getSource(),
                                                dataSource.get(commandContext),
                                                NbtPathArgument.getNbtPath(commandContext, "path"),
                                                i -> new NbtFloat((float)(i * DoubleArgumentType.getDouble(commandContext, "scale"))),
                                                bl
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("short")
                                .then(
                                    CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            literalCommandNode,
                                            commandContext -> storeData(
                                                commandContext.getSource(),
                                                dataSource.get(commandContext),
                                                NbtPathArgument.getNbtPath(commandContext, "path"),
                                                i -> new NbtShort((short)(i * DoubleArgumentType.getDouble(commandContext, "scale"))),
                                                bl
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("long")
                                .then(
                                    CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            literalCommandNode,
                                            commandContext -> storeData(
                                                commandContext.getSource(),
                                                dataSource.get(commandContext),
                                                NbtPathArgument.getNbtPath(commandContext, "path"),
                                                i -> new NbtLong((long)(i * DoubleArgumentType.getDouble(commandContext, "scale"))),
                                                bl
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("double")
                                .then(
                                    CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            literalCommandNode,
                                            commandContext -> storeData(
                                                commandContext.getSource(),
                                                dataSource.get(commandContext),
                                                NbtPathArgument.getNbtPath(commandContext, "path"),
                                                i -> new NbtDouble(i * DoubleArgumentType.getDouble(commandContext, "scale")),
                                                bl
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("byte")
                                .then(
                                    CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            literalCommandNode,
                                            commandContext -> storeData(
                                                commandContext.getSource(),
                                                dataSource.get(commandContext),
                                                NbtPathArgument.getNbtPath(commandContext, "path"),
                                                i -> new NbtByte((byte)(i * DoubleArgumentType.getDouble(commandContext, "scale"))),
                                                bl
                                            )
                                        )
                                )
                        )
                )
            );
        }

        return literalArgumentBuilder;
    }

    private static CommandSourceStack storeValue(
        CommandSourceStack commandSourceStack, Collection<String> collection, ScoreboardObjective scoreboardObjective, boolean bl
    ) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        return commandSourceStack.withCallback((commandContext, bl2, i) -> {
            for (String string : collection) {
                ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
                int j = bl ? i : (bl2 ? 1 : 0);
                scoreboardScore.set(j);
            }
        }, CALLBACK_CHAINER);
    }

    private static CommandSourceStack storeValue(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, boolean bl, boolean bl2) {
        return commandSourceStack.withCallback((commandContext, bl3, i) -> {
            int j = bl2 ? i : (bl3 ? 1 : 0);
            if (bl) {
                customBossEvent.setValue(j);
            } else {
                customBossEvent.setMaxValue(j);
            }
        }, CALLBACK_CHAINER);
    }

    private static CommandSourceStack storeData(
        CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath, IntFunction<NbtElement> intFunction, boolean bl
    ) {
        return commandSourceStack.withCallback((commandContext, bl2, i) -> {
            try {
                NbtCompound nbtCompound = dataAccess.getData();
                int j = bl ? i : (bl2 ? 1 : 0);
                nbtPath.getOrCreate(nbtCompound, () -> intFunction.apply(j));
                dataAccess.setData(nbtCompound);
            } catch (CommandSyntaxException var9) {
            }
        }, CALLBACK_CHAINER);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditionals(
        CommandNode<CommandSourceStack> commandNode, LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder, boolean bl
    ) {
        literalArgumentBuilder.then(
                CommandManager.literal("block")
                    .then(
                        CommandManager.argument("pos", BlockPosArgument.blockPos())
                            .then(
                                addConditional(
                                    commandNode,
                                    CommandManager.argument("block", BlockPredicateArgument.blockPredicate()),
                                    bl,
                                    commandContext -> BlockPredicateArgument.getBlockPredicate(commandContext, "block")
                                        .test(
                                            new BlockPointer(
                                                commandContext.getSource().getWorld(), BlockPosArgument.getLoadedBlockPos(commandContext, "pos"), true
                                            )
                                        )
                                )
                            )
                    )
            )
            .then(
                CommandManager.literal("score")
                    .then(
                        CommandManager.argument("target", ScoreHolderArgument.scoreHolder())
                            .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                            .then(
                                CommandManager.argument("targetObjective", ObjectiveArgument.objective())
                                    .then(
                                        CommandManager.literal("=")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                                    .then(
                                                        addConditional(
                                                            commandNode,
                                                            CommandManager.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            bl,
                                                            commandContext -> testScoreCondition(commandContext, Integer::equals)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("<")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                                    .then(
                                                        addConditional(
                                                            commandNode,
                                                            CommandManager.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            bl,
                                                            commandContext -> testScoreCondition(commandContext, (integer, integer2) -> integer < integer2)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("<=")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                                    .then(
                                                        addConditional(
                                                            commandNode,
                                                            CommandManager.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            bl,
                                                            commandContext -> testScoreCondition(commandContext, (integer, integer2) -> integer <= integer2)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal(">")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                                    .then(
                                                        addConditional(
                                                            commandNode,
                                                            CommandManager.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            bl,
                                                            commandContext -> testScoreCondition(commandContext, (integer, integer2) -> integer > integer2)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal(">=")
                                            .then(
                                                CommandManager.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                                    .then(
                                                        addConditional(
                                                            commandNode,
                                                            CommandManager.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            bl,
                                                            commandContext -> testScoreCondition(commandContext, (integer, integer2) -> integer >= integer2)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("matches")
                                            .then(
                                                addConditional(
                                                    commandNode,
                                                    CommandManager.argument("range", RangeArgument.intRange()),
                                                    bl,
                                                    commandContext -> testScoreMatch(commandContext, RangeArgument.Ints.getRange(commandContext, "range"))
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
                                            .then(addBlocksConditionLogic(commandNode, CommandManager.literal("all"), bl, false))
                                            .then(addBlocksConditionLogic(commandNode, CommandManager.literal("masked"), bl, true))
                                    )
                            )
                    )
            )
            .then(
                CommandManager.literal("entity")
                    .then(
                        CommandManager.argument("entities", EntityArgument.entities())
                            .fork(
                                commandNode,
                                commandContext -> getSourceOrEmptyForConditionFork(
                                    commandContext, bl, !EntityArgument.getOptionalEntities(commandContext, "entities").isEmpty()
                                )
                            )
                            .executes(m_96832678(bl, commandContext -> EntityArgument.getOptionalEntities(commandContext, "entities").size()))
                    )
            );

        for (DataCommand.DataSource dataSource : DataCommand.f_68976384) {
            literalArgumentBuilder.then(
                dataSource.wrap(
                    CommandManager.literal("data"),
                    argumentBuilder -> argumentBuilder.then(
                        CommandManager.argument("path", NbtPathArgument.nbtPath())
                            .fork(
                                commandNode,
                                commandContext -> getSourceOrEmptyForConditionFork(
                                    commandContext, bl, m_43670920(dataSource.get(commandContext), NbtPathArgument.getNbtPath(commandContext, "path")) > 0
                                )
                            )
                            .executes(
                                m_96832678(bl, commandContext -> m_43670920(dataSource.get(commandContext), NbtPathArgument.getNbtPath(commandContext, "path")))
                            )
                    )
                )
            );
        }

        return literalArgumentBuilder;
    }

    private static Command<CommandSourceStack> m_96832678(boolean bl, ExecuteCommand.C_40599612 c_40599612) {
        return bl ? commandContext -> {
            int i = c_40599612.m_71471689(commandContext);
            if (i > 0) {
                commandContext.getSource().sendSuccess(new TranslatableText("commands.execute.conditional.pass_count", i), false);
                return i;
            } else {
                throw CONDITIONAL_FAILED_EXCEPTION.create();
            }
        } : commandContext -> {
            int i = c_40599612.m_71471689(commandContext);
            if (i == 0) {
                commandContext.getSource().sendSuccess(new TranslatableText("commands.execute.conditional.pass"), false);
                return 1;
            } else {
                throw CONDITIONAL_FAILED_COUNT_EXCEPTION.create(i);
            }
        };
    }

    private static int m_43670920(DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        return nbtPath.get(dataAccess.getData());
    }

    private static boolean testScoreCondition(CommandContext<CommandSourceStack> commandContext, BiPredicate<Integer, Integer> biPredicate) throws CommandSyntaxException {
        String string = ScoreHolderArgument.getName(commandContext, "target");
        ScoreboardObjective scoreboardObjective = ObjectiveArgument.getObjective(commandContext, "targetObjective");
        String string2 = ScoreHolderArgument.getName(commandContext, "source");
        ScoreboardObjective scoreboardObjective2 = ObjectiveArgument.getObjective(commandContext, "sourceObjective");
        Scoreboard scoreboard = commandContext.getSource().getServer().getScoreboard();
        if (scoreboard.hasScore(string, scoreboardObjective) && scoreboard.hasScore(string2, scoreboardObjective2)) {
            ScoreboardScore scoreboardScore = scoreboard.getScore(string, scoreboardObjective);
            ScoreboardScore scoreboardScore2 = scoreboard.getScore(string2, scoreboardObjective2);
            return biPredicate.test(scoreboardScore.get(), scoreboardScore2.get());
        } else {
            return false;
        }
    }

    private static boolean testScoreMatch(CommandContext<CommandSourceStack> commandContext, NumberPredicate.Ints ints) throws CommandSyntaxException {
        String string = ScoreHolderArgument.getName(commandContext, "target");
        ScoreboardObjective scoreboardObjective = ObjectiveArgument.getObjective(commandContext, "targetObjective");
        Scoreboard scoreboard = commandContext.getSource().getServer().getScoreboard();
        return !scoreboard.hasScore(string, scoreboardObjective) ? false : ints.test(scoreboard.getScore(string, scoreboardObjective).get());
    }

    private static Collection<CommandSourceStack> getSourceOrEmptyForConditionFork(CommandContext<CommandSourceStack> commandContext, boolean bl, boolean bl2) {
        return bl2 == bl ? Collections.singleton(commandContext.getSource()) : Collections.emptyList();
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditional(
        CommandNode<CommandSourceStack> commandNode,
        ArgumentBuilder<CommandSourceStack, ?> argumentBuilder,
        boolean bl,
        ExecuteCommand.CommandPredicate commandPredicate
    ) {
        return argumentBuilder.fork(commandNode, commandContext -> getSourceOrEmptyForConditionFork(commandContext, bl, commandPredicate.test(commandContext)))
            .executes(commandContext -> {
                if (bl == commandPredicate.test(commandContext)) {
                    commandContext.getSource().sendSuccess(new TranslatableText("commands.execute.conditional.pass"), false);
                    return 1;
                } else {
                    throw CONDITIONAL_FAILED_EXCEPTION.create();
                }
            });
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addBlocksConditionLogic(
        CommandNode<CommandSourceStack> commandNode, ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, boolean bl, boolean bl2
    ) {
        return argumentBuilder.fork(
                commandNode, commandContext -> getSourceOrEmptyForConditionFork(commandContext, bl, testBlocksCondition(commandContext, bl2).isPresent())
            )
            .executes(
                bl
                    ? commandContext -> executePositiveBlockCondition(commandContext, bl2)
                    : commandContext -> executeNegativeBlockCondition(commandContext, bl2)
            );
    }

    private static int executePositiveBlockCondition(CommandContext<CommandSourceStack> commandContext, boolean bl) throws CommandSyntaxException {
        OptionalInt optionalInt = testBlocksCondition(commandContext, bl);
        if (optionalInt.isPresent()) {
            commandContext.getSource().sendSuccess(new TranslatableText("commands.execute.conditional.pass_count", optionalInt.getAsInt()), false);
            return optionalInt.getAsInt();
        } else {
            throw CONDITIONAL_FAILED_EXCEPTION.create();
        }
    }

    private static int executeNegativeBlockCondition(CommandContext<CommandSourceStack> commandContext, boolean bl) throws CommandSyntaxException {
        OptionalInt optionalInt = testBlocksCondition(commandContext, bl);
        if (optionalInt.isPresent()) {
            throw CONDITIONAL_FAILED_COUNT_EXCEPTION.create(optionalInt.getAsInt());
        }

        commandContext.getSource().sendSuccess(new TranslatableText("commands.execute.conditional.pass"), false);
        return 1;
    }

    private static OptionalInt testBlocksCondition(CommandContext<CommandSourceStack> commandContext, boolean bl) throws CommandSyntaxException {
        return testBlocksCondition(
            commandContext.getSource().getWorld(),
            BlockPosArgument.getLoadedBlockPos(commandContext, "start"),
            BlockPosArgument.getLoadedBlockPos(commandContext, "end"),
            BlockPosArgument.getLoadedBlockPos(commandContext, "destination"),
            bl
        );
    }

    private static OptionalInt testBlocksCondition(ServerWorld serverWorld, BlockPos blockPos, BlockPos blockPos2, BlockPos blockPos3, boolean bl) throws CommandSyntaxException {
        StructureBox structureBox = new StructureBox(blockPos, blockPos2);
        StructureBox structureBox2 = new StructureBox(blockPos3, blockPos3.add(structureBox.getDiagonal()));
        BlockPos blockPos4 = new BlockPos(
            structureBox2.minX - structureBox.minX, structureBox2.minY - structureBox.minY, structureBox2.minZ - structureBox.minZ
        );
        int i = structureBox.getSpanX() * structureBox.getSpanY() * structureBox.getSpanZ();
        if (i > 32768) {
            throw TOO_MANY_BLOCKS_EXCEPTION.create(32768, i);
        }

        int j = 0;

        for (int k = structureBox.minZ; k <= structureBox.maxZ; k++) {
            for (int l = structureBox.minY; l <= structureBox.maxY; l++) {
                for (int m = structureBox.minX; m <= structureBox.maxX; m++) {
                    BlockPos blockPos5 = new BlockPos(m, l, k);
                    BlockPos blockPos6 = blockPos5.add(blockPos4);
                    BlockState blockState = serverWorld.getBlockState(blockPos5);
                    if (!bl || blockState.getBlock() != Blocks.AIR) {
                        if (blockState != serverWorld.getBlockState(blockPos6)) {
                            return OptionalInt.empty();
                        }

                        BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos5);
                        BlockEntity blockEntity2 = serverWorld.getBlockEntity(blockPos6);
                        if (blockEntity != null) {
                            if (blockEntity2 == null) {
                                return OptionalInt.empty();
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
                                return OptionalInt.empty();
                            }
                        }

                        j++;
                    }
                }
            }
        }

        return OptionalInt.of(j);
    }

    @FunctionalInterface
    interface C_40599612 {
        int m_71471689(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;
    }

    @FunctionalInterface
    interface CommandPredicate {
        boolean test(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;
    }
}

