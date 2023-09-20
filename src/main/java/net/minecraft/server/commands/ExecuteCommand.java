package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.HeightmapTypeArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Attackable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;

public class ExecuteCommand {
    private static final int MAX_TEST_AREA = 32768;
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType(
        (maxBlocks, specifiedBlocks) -> Component.translatable("commands.execute.blocks.toobig", maxBlocks, specifiedBlocks)
    );
    private static final SimpleCommandExceptionType ERROR_CONDITIONAL_FAILED = new SimpleCommandExceptionType(
        Component.translatable("commands.execute.conditional.fail")
    );
    private static final DynamicCommandExceptionType ERROR_CONDITIONAL_FAILED_COUNT = new DynamicCommandExceptionType(
        count -> Component.translatable("commands.execute.conditional.fail_count", count)
    );
    private static final BinaryOperator<ResultConsumer<CommandSourceStack>> CALLBACK_CHAINER = (resultConsumer1, resultConsumer2) -> (commandContext, bl, i) -> {
        resultConsumer1.onCommandComplete(commandContext, bl, i);
        resultConsumer2.onCommandComplete(commandContext, bl, i);
    };
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_PREDICATE = (context, builder) -> {
        LootDataManager lootDataManager = context.getSource().getServer().getLootData();
        return SharedSuggestionProvider.suggestResource(lootDataManager.getKeys(LootDataType.PREDICATE), builder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = dispatcher.register(Commands.literal("execute").requires(source -> source.hasPermission(2)));
        dispatcher.register(
            Commands.literal("execute")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("run").redirect(dispatcher.getRoot()))
                .then(addConditionals(literalCommandNode, Commands.literal("if"), true, context))
                .then(addConditionals(literalCommandNode, Commands.literal("unless"), false, context))
                .then(Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(literalCommandNode, contextx -> {
                    List<CommandSourceStack> list = Lists.newArrayList();

                    for (Entity entity : EntityArgument.getOptionalEntities(contextx, "targets")) {
                        list.add(((CommandSourceStack)contextx.getSource()).withEntity(entity));
                    }

                    return list;
                })))
                .then(
                    Commands.literal("at")
                        .then(
                            Commands.argument("targets", EntityArgument.entities())
                                .fork(
                                    literalCommandNode,
                                    contextx -> {
                                        List<CommandSourceStack> list = Lists.newArrayList();

                                        for (Entity entity : EntityArgument.getOptionalEntities(contextx, "targets")) {
                                            list.add(
                                                ((CommandSourceStack)contextx.getSource())
                                                    .withLevel((ServerLevel)entity.level())
                                                    .withPosition(entity.position())
                                                    .withRotation(entity.getRotationVector())
                                            );
                                        }

                                        return list;
                                    }
                                )
                        )
                )
                .then(
                    Commands.literal("store")
                        .then(wrapStores(literalCommandNode, Commands.literal("result"), true))
                        .then(wrapStores(literalCommandNode, Commands.literal("success"), false))
                )
                .then(
                    Commands.literal("positioned")
                        .then(
                            Commands.argument("pos", Vec3Argument.vec3())
                                .redirect(
                                    literalCommandNode,
                                    contextx -> ((CommandSourceStack)contextx.getSource())
                                        .withPosition(Vec3Argument.getVec3(contextx, "pos"))
                                        .withAnchor(EntityAnchorArgument.Anchor.FEET)
                                )
                        )
                        .then(Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(literalCommandNode, contextx -> {
                            List<CommandSourceStack> list = Lists.newArrayList();

                            for (Entity entity : EntityArgument.getOptionalEntities(contextx, "targets")) {
                                list.add(((CommandSourceStack)contextx.getSource()).withPosition(entity.position()));
                            }

                            return list;
                        })))
                        .then(
                            Commands.literal("over")
                                .then(Commands.argument("heightmap", HeightmapTypeArgument.heightmap()).redirect(literalCommandNode, contextx -> {
                                    Vec3 vec3 = ((CommandSourceStack)contextx.getSource()).getPosition();
                                    ServerLevel serverLevel = ((CommandSourceStack)contextx.getSource()).getLevel();
                                    double d = vec3.x();
                                    double e = vec3.z();
                                    if (!serverLevel.hasChunk(SectionPos.blockToSectionCoord(d), SectionPos.blockToSectionCoord(e))) {
                                        throw BlockPosArgument.ERROR_NOT_LOADED.create();
                                    }

                                    int i = serverLevel.getHeight(HeightmapTypeArgument.getHeightmap(contextx, "heightmap"), Mth.floor(d), Mth.floor(e));
                                    return ((CommandSourceStack)contextx.getSource()).withPosition(new Vec3(d, i, e));
                                }))
                        )
                )
                .then(
                    Commands.literal("rotated")
                        .then(
                            Commands.argument("rot", RotationArgument.rotation())
                                .redirect(
                                    literalCommandNode,
                                    contextx -> ((CommandSourceStack)contextx.getSource())
                                        .withRotation(RotationArgument.getRotation(contextx, "rot").getRotation((CommandSourceStack)contextx.getSource()))
                                )
                        )
                        .then(Commands.literal("as").then(Commands.argument("targets", EntityArgument.entities()).fork(literalCommandNode, contextx -> {
                            List<CommandSourceStack> list = Lists.newArrayList();

                            for (Entity entity : EntityArgument.getOptionalEntities(contextx, "targets")) {
                                list.add(((CommandSourceStack)contextx.getSource()).withRotation(entity.getRotationVector()));
                            }

                            return list;
                        })))
                )
                .then(
                    Commands.literal("facing")
                        .then(
                            Commands.literal("entity")
                                .then(
                                    Commands.argument("targets", EntityArgument.entities())
                                        .then(Commands.argument("anchor", EntityAnchorArgument.anchor()).fork(literalCommandNode, contextx -> {
                                            List<CommandSourceStack> list = Lists.newArrayList();
                                            EntityAnchorArgument.Anchor anchor = EntityAnchorArgument.getAnchor(contextx, "anchor");

                                            for (Entity entity : EntityArgument.getOptionalEntities(contextx, "targets")) {
                                                list.add(((CommandSourceStack)contextx.getSource()).facing(entity, anchor));
                                            }

                                            return list;
                                        }))
                                )
                        )
                        .then(
                            Commands.argument("pos", Vec3Argument.vec3())
                                .redirect(
                                    literalCommandNode, contextx -> ((CommandSourceStack)contextx.getSource()).facing(Vec3Argument.getVec3(contextx, "pos"))
                                )
                        )
                )
                .then(
                    Commands.literal("align")
                        .then(
                            Commands.argument("axes", SwizzleArgument.swizzle())
                                .redirect(
                                    literalCommandNode,
                                    contextx -> ((CommandSourceStack)contextx.getSource())
                                        .withPosition(
                                            ((CommandSourceStack)contextx.getSource()).getPosition().align(SwizzleArgument.getSwizzle(contextx, "axes"))
                                        )
                                )
                        )
                )
                .then(
                    Commands.literal("anchored")
                        .then(
                            Commands.argument("anchor", EntityAnchorArgument.anchor())
                                .redirect(
                                    literalCommandNode,
                                    contextx -> ((CommandSourceStack)contextx.getSource()).withAnchor(EntityAnchorArgument.getAnchor(contextx, "anchor"))
                                )
                        )
                )
                .then(
                    Commands.literal("in")
                        .then(
                            Commands.argument("dimension", DimensionArgument.dimension())
                                .redirect(
                                    literalCommandNode,
                                    contextx -> ((CommandSourceStack)contextx.getSource()).withLevel(DimensionArgument.getDimension(contextx, "dimension"))
                                )
                        )
                )
                .then(
                    Commands.literal("summon")
                        .then(
                            Commands.argument("entity", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                                .redirect(
                                    literalCommandNode,
                                    contextx -> spawnEntityAndRedirect(
                                        (CommandSourceStack)contextx.getSource(), ResourceArgument.getSummonableEntityType(contextx, "entity")
                                    )
                                )
                        )
                )
                .then(createRelationOperations(literalCommandNode, Commands.literal("on")))
        );
    }

    private static ArgumentBuilder<CommandSourceStack, ?> wrapStores(
        LiteralCommandNode<CommandSourceStack> parent, LiteralArgumentBuilder<CommandSourceStack> literal, boolean storingResult
    ) {
        literal.then(
            Commands.literal("score")
                .then(
                    Commands.argument("targets", ScoreHolderArgument.scoreHolders())
                        .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                        .then(
                            Commands.argument("objective", ObjectiveArgument.objective())
                                .redirect(
                                    parent,
                                    context -> storeValue(
                                        context.getSource(),
                                        ScoreHolderArgument.getNamesWithDefaultWildcard(context, "targets"),
                                        ObjectiveArgument.getObjective(context, "objective"),
                                        storingResult
                                    )
                                )
                        )
                )
        );
        literal.then(
            Commands.literal("bossbar")
                .then(
                    Commands.argument("id", ResourceLocationArgument.id())
                        .suggests(BossBarCommands.SUGGEST_BOSS_BAR)
                        .then(
                            Commands.literal("value")
                                .redirect(parent, context -> storeValue(context.getSource(), BossBarCommands.getBossBar(context), true, storingResult))
                        )
                        .then(
                            Commands.literal("max")
                                .redirect(parent, context -> storeValue(context.getSource(), BossBarCommands.getBossBar(context), false, storingResult))
                        )
                )
        );

        for (DataCommands.DataProvider dataProvider : DataCommands.TARGET_PROVIDERS) {
            dataProvider.wrap(
                literal,
                commandNode -> commandNode.then(
                    Commands.argument("path", NbtPathArgument.nbtPath())
                        .then(
                            Commands.literal("int")
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            parent,
                                            context -> storeData(
                                                context.getSource(),
                                                dataProvider.access(context),
                                                NbtPathArgument.getPath(context, "path"),
                                                result -> IntTag.valueOf((int)(result * DoubleArgumentType.getDouble(context, "scale"))),
                                                storingResult
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("float")
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            parent,
                                            context -> storeData(
                                                context.getSource(),
                                                dataProvider.access(context),
                                                NbtPathArgument.getPath(context, "path"),
                                                result -> FloatTag.valueOf((float)(result * DoubleArgumentType.getDouble(context, "scale"))),
                                                storingResult
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("short")
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            parent,
                                            context -> storeData(
                                                context.getSource(),
                                                dataProvider.access(context),
                                                NbtPathArgument.getPath(context, "path"),
                                                result -> ShortTag.valueOf((short)(result * DoubleArgumentType.getDouble(context, "scale"))),
                                                storingResult
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("long")
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            parent,
                                            context -> storeData(
                                                context.getSource(),
                                                dataProvider.access(context),
                                                NbtPathArgument.getPath(context, "path"),
                                                result -> LongTag.valueOf((long)(result * DoubleArgumentType.getDouble(context, "scale"))),
                                                storingResult
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("double")
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            parent,
                                            context -> storeData(
                                                context.getSource(),
                                                dataProvider.access(context),
                                                NbtPathArgument.getPath(context, "path"),
                                                result -> DoubleTag.valueOf(result * DoubleArgumentType.getDouble(context, "scale")),
                                                storingResult
                                            )
                                        )
                                )
                        )
                        .then(
                            Commands.literal("byte")
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .redirect(
                                            parent,
                                            context -> storeData(
                                                context.getSource(),
                                                dataProvider.access(context),
                                                NbtPathArgument.getPath(context, "path"),
                                                result -> ByteTag.valueOf((byte)(result * DoubleArgumentType.getDouble(context, "scale"))),
                                                storingResult
                                            )
                                        )
                                )
                        )
                )
            );
        }

        return literal;
    }

    private static CommandSourceStack storeValue(CommandSourceStack source, Collection<String> targets, Objective objective, boolean storingResult) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        return source.withCallback((commandContext, bl2, i) -> {
            for (String string : targets) {
                Score score = scoreboard.getOrCreatePlayerScore(string, objective);
                int j = storingResult ? i : (bl2 ? 1 : 0);
                score.setScore(j);
            }
        }, CALLBACK_CHAINER);
    }

    private static CommandSourceStack storeValue(CommandSourceStack source, CustomBossEvent bar, boolean storingValue, boolean storingResult) {
        return source.withCallback((commandContext, bl3, i) -> {
            int j = storingResult ? i : (bl3 ? 1 : 0);
            if (storingValue) {
                bar.setValue(j);
            } else {
                bar.setMax(j);
            }
        }, CALLBACK_CHAINER);
    }

    private static CommandSourceStack storeData(
        CommandSourceStack source, DataAccessor accessor, NbtPathArgument.NbtPath path, IntFunction<Tag> tagConverter, boolean storingResult
    ) {
        return source.withCallback((commandContext, bl2, i) -> {
            try {
                CompoundTag compoundTag = accessor.getData();
                int j = storingResult ? i : (bl2 ? 1 : 0);
                path.set(compoundTag, tagConverter.apply(j));
                accessor.setData(compoundTag);
            } catch (CommandSyntaxException var9) {
            }
        }, CALLBACK_CHAINER);
    }

    private static boolean isChunkLoaded(ServerLevel level, BlockPos pos) {
        ChunkPos chunkPos = new ChunkPos(pos);
        LevelChunk levelChunk = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
        return levelChunk == null ? false : levelChunk.getFullStatus() == FullChunkStatus.ENTITY_TICKING && level.areEntitiesLoaded(chunkPos.toLong());
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditionals(
        CommandNode<CommandSourceStack> parent, LiteralArgumentBuilder<CommandSourceStack> literal, boolean isIf, CommandBuildContext context
    ) {
        literal.then(
                Commands.literal("block")
                    .then(
                        Commands.argument("pos", BlockPosArgument.blockPos())
                            .then(
                                addConditional(
                                    parent,
                                    Commands.argument("block", BlockPredicateArgument.blockPredicate(context)),
                                    isIf,
                                    contextx -> BlockPredicateArgument.getBlockPredicate(contextx, "block")
                                        .test(
                                            new BlockInWorld(
                                                ((CommandSourceStack)contextx.getSource()).getLevel(),
                                                BlockPosArgument.getLoadedBlockPos(contextx, "pos"),
                                                true
                                            )
                                        )
                                )
                            )
                    )
            )
            .then(
                Commands.literal("biome")
                    .then(
                        Commands.argument("pos", BlockPosArgument.blockPos())
                            .then(
                                addConditional(
                                    parent,
                                    Commands.argument("biome", ResourceOrTagArgument.resourceOrTag(context, Registries.BIOME)),
                                    isIf,
                                    contextx -> ResourceOrTagArgument.getResourceOrTag(contextx, "biome", Registries.BIOME)
                                        .test(
                                            ((CommandSourceStack)contextx.getSource()).getLevel().getBiome(BlockPosArgument.getLoadedBlockPos(contextx, "pos"))
                                        )
                                )
                            )
                    )
            )
            .then(
                Commands.literal("loaded")
                    .then(
                        addConditional(
                            parent,
                            Commands.argument("pos", BlockPosArgument.blockPos()),
                            isIf,
                            contextx -> isChunkLoaded(((CommandSourceStack)contextx.getSource()).getLevel(), BlockPosArgument.getBlockPos(contextx, "pos"))
                        )
                    )
            )
            .then(
                Commands.literal("dimension")
                    .then(
                        addConditional(
                            parent,
                            Commands.argument("dimension", DimensionArgument.dimension()),
                            isIf,
                            contextx -> DimensionArgument.getDimension(contextx, "dimension") == ((CommandSourceStack)contextx.getSource()).getLevel()
                        )
                    )
            )
            .then(
                Commands.literal("score")
                    .then(
                        Commands.argument("target", ScoreHolderArgument.scoreHolder())
                            .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                            .then(
                                Commands.argument("targetObjective", ObjectiveArgument.objective())
                                    .then(
                                        Commands.literal("=")
                                            .then(
                                                Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                    .then(
                                                        addConditional(
                                                            parent,
                                                            Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            isIf,
                                                            contextx -> checkScore(contextx, Integer::equals)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        Commands.literal("<")
                                            .then(
                                                Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                    .then(
                                                        addConditional(
                                                            parent,
                                                            Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            isIf,
                                                            contextx -> checkScore(contextx, (targetScore, sourceScore) -> targetScore < sourceScore)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        Commands.literal("<=")
                                            .then(
                                                Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                    .then(
                                                        addConditional(
                                                            parent,
                                                            Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            isIf,
                                                            contextx -> checkScore(contextx, (targetScore, sourceScore) -> targetScore <= sourceScore)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        Commands.literal(">")
                                            .then(
                                                Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                    .then(
                                                        addConditional(
                                                            parent,
                                                            Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            isIf,
                                                            contextx -> checkScore(contextx, (targetScore, sourceScore) -> targetScore > sourceScore)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        Commands.literal(">=")
                                            .then(
                                                Commands.argument("source", ScoreHolderArgument.scoreHolder())
                                                    .suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS)
                                                    .then(
                                                        addConditional(
                                                            parent,
                                                            Commands.argument("sourceObjective", ObjectiveArgument.objective()),
                                                            isIf,
                                                            contextx -> checkScore(contextx, (targetScore, sourceScore) -> targetScore >= sourceScore)
                                                        )
                                                    )
                                            )
                                    )
                                    .then(
                                        Commands.literal("matches")
                                            .then(
                                                addConditional(
                                                    parent,
                                                    Commands.argument("range", RangeArgument.intRange()),
                                                    isIf,
                                                    contextx -> checkScore(contextx, RangeArgument.Ints.getRange(contextx, "range"))
                                                )
                                            )
                                    )
                            )
                    )
            )
            .then(
                Commands.literal("blocks")
                    .then(
                        Commands.argument("start", BlockPosArgument.blockPos())
                            .then(
                                Commands.argument("end", BlockPosArgument.blockPos())
                                    .then(
                                        Commands.argument("destination", BlockPosArgument.blockPos())
                                            .then(addIfBlocksConditional(parent, Commands.literal("all"), isIf, false))
                                            .then(addIfBlocksConditional(parent, Commands.literal("masked"), isIf, true))
                                    )
                            )
                    )
            )
            .then(
                Commands.literal("entity")
                    .then(
                        Commands.argument("entities", EntityArgument.entities())
                            .fork(parent, contextx -> expect(contextx, isIf, !EntityArgument.getOptionalEntities(contextx, "entities").isEmpty()))
                            .executes(createNumericConditionalHandler(isIf, contextx -> EntityArgument.getOptionalEntities(contextx, "entities").size()))
                    )
            )
            .then(
                Commands.literal("predicate")
                    .then(
                        addConditional(
                            parent,
                            Commands.argument("predicate", ResourceLocationArgument.id()).suggests(SUGGEST_PREDICATE),
                            isIf,
                            contextx -> checkCustomPredicate(
                                (CommandSourceStack)contextx.getSource(), ResourceLocationArgument.getPredicate(contextx, "predicate")
                            )
                        )
                    )
            );

        for (DataCommands.DataProvider dataProvider : DataCommands.SOURCE_PROVIDERS) {
            literal.then(
                dataProvider.wrap(
                    Commands.literal("data"),
                    argumentBuilder -> argumentBuilder.then(
                        Commands.argument("path", NbtPathArgument.nbtPath())
                            .fork(
                                parent,
                                contextx -> expect(
                                    contextx, isIf, checkMatchingData(dataProvider.access(contextx), NbtPathArgument.getPath(contextx, "path")) > 0
                                )
                            )
                            .executes(
                                createNumericConditionalHandler(
                                    isIf, contextx -> checkMatchingData(dataProvider.access(contextx), NbtPathArgument.getPath(contextx, "path"))
                                )
                            )
                    )
                )
            );
        }

        return literal;
    }

    private static Command<CommandSourceStack> createNumericConditionalHandler(boolean isIf, ExecuteCommand.CommandNumericPredicate predicate) {
        return isIf ? context -> {
            int i = predicate.test(context);
            if (i > 0) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass_count", i), false);
                return i;
            } else {
                throw ERROR_CONDITIONAL_FAILED.create();
            }
        } : context -> {
            int i = predicate.test(context);
            if (i == 0) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
                return 1;
            } else {
                throw ERROR_CONDITIONAL_FAILED_COUNT.create(i);
            }
        };
    }

    private static int checkMatchingData(DataAccessor accessor, NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        return path.countMatching(accessor.getData());
    }

    private static boolean checkScore(CommandContext<CommandSourceStack> context, BiPredicate<Integer, Integer> comparison) throws CommandSyntaxException {
        String string = ScoreHolderArgument.getName(context, "target");
        Objective objective = ObjectiveArgument.getObjective(context, "targetObjective");
        String string2 = ScoreHolderArgument.getName(context, "source");
        Objective objective2 = ObjectiveArgument.getObjective(context, "sourceObjective");
        Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        if (scoreboard.hasPlayerScore(string, objective) && scoreboard.hasPlayerScore(string2, objective2)) {
            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
            Score score2 = scoreboard.getOrCreatePlayerScore(string2, objective2);
            return comparison.test(score.getScore(), score2.getScore());
        } else {
            return false;
        }
    }

    private static boolean checkScore(CommandContext<CommandSourceStack> context, MinMaxBounds.Ints bounds) throws CommandSyntaxException {
        String string = ScoreHolderArgument.getName(context, "target");
        Objective objective = ObjectiveArgument.getObjective(context, "targetObjective");
        Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        return !scoreboard.hasPlayerScore(string, objective) ? false : bounds.matches(scoreboard.getOrCreatePlayerScore(string, objective).getScore());
    }

    private static boolean checkCustomPredicate(CommandSourceStack source, LootItemCondition predicate) {
        ServerLevel serverLevel = source.getLevel();
        LootParams lootParams = new LootParams.Builder(serverLevel)
            .withParameter(LootContextParams.ORIGIN, source.getPosition())
            .withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity())
            .create(LootContextParamSets.COMMAND);
        LootContext lootContext = new LootContext.Builder(lootParams).create(Optional.empty());
        lootContext.pushVisitedElement(LootContext.createVisitedEntry(predicate));
        return predicate.test(lootContext);
    }

    /**
     * If actual and expected match, returns a collection containing only the source player.
     */
    private static Collection<CommandSourceStack> expect(CommandContext<CommandSourceStack> context, boolean actual, boolean expected) {
        return expected == actual ? Collections.singleton(context.getSource()) : Collections.emptyList();
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addConditional(
        CommandNode<CommandSourceStack> commandNode, ArgumentBuilder<CommandSourceStack, ?> builder, boolean value, ExecuteCommand.CommandPredicate test
    ) {
        return builder.fork(commandNode, context -> expect(context, value, test.test(context))).executes(context -> {
            if (value == test.test(context)) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
                return 1;
            } else {
                throw ERROR_CONDITIONAL_FAILED.create();
            }
        });
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addIfBlocksConditional(
        CommandNode<CommandSourceStack> commandNode, ArgumentBuilder<CommandSourceStack, ?> literal, boolean isIf, boolean isMasked
    ) {
        return literal.fork(commandNode, context -> expect(context, isIf, checkRegions(context, isMasked).isPresent()))
            .executes(isIf ? context -> checkIfRegions(context, isMasked) : context -> checkUnlessRegions(context, isMasked));
    }

    private static int checkIfRegions(CommandContext<CommandSourceStack> context, boolean isMasked) throws CommandSyntaxException {
        OptionalInt optionalInt = checkRegions(context, isMasked);
        if (optionalInt.isPresent()) {
            context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass_count", optionalInt.getAsInt()), false);
            return optionalInt.getAsInt();
        } else {
            throw ERROR_CONDITIONAL_FAILED.create();
        }
    }

    private static int checkUnlessRegions(CommandContext<CommandSourceStack> context, boolean isMasked) throws CommandSyntaxException {
        OptionalInt optionalInt = checkRegions(context, isMasked);
        if (optionalInt.isPresent()) {
            throw ERROR_CONDITIONAL_FAILED_COUNT.create(optionalInt.getAsInt());
        }

        context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
        return 1;
    }

    private static OptionalInt checkRegions(CommandContext<CommandSourceStack> context, boolean isMasked) throws CommandSyntaxException {
        return checkRegions(
            context.getSource().getLevel(),
            BlockPosArgument.getLoadedBlockPos(context, "start"),
            BlockPosArgument.getLoadedBlockPos(context, "end"),
            BlockPosArgument.getLoadedBlockPos(context, "destination"),
            isMasked
        );
    }

    private static OptionalInt checkRegions(ServerLevel level, BlockPos begin, BlockPos end, BlockPos destination, boolean isMasked) throws CommandSyntaxException {
        BoundingBox boundingBox = BoundingBox.fromCorners(begin, end);
        BoundingBox boundingBox2 = BoundingBox.fromCorners(destination, destination.offset(boundingBox.getLength()));
        BlockPos blockPos = new BlockPos(
            boundingBox2.minX() - boundingBox.minX(), boundingBox2.minY() - boundingBox.minY(), boundingBox2.minZ() - boundingBox.minZ()
        );
        int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
        if (i > 32768) {
            throw ERROR_AREA_TOO_LARGE.create(32768, i);
        }

        int j = 0;

        for (int k = boundingBox.minZ(); k <= boundingBox.maxZ(); k++) {
            for (int l = boundingBox.minY(); l <= boundingBox.maxY(); l++) {
                for (int m = boundingBox.minX(); m <= boundingBox.maxX(); m++) {
                    BlockPos blockPos2 = new BlockPos(m, l, k);
                    BlockPos blockPos3 = blockPos2.offset(blockPos);
                    BlockState blockState = level.getBlockState(blockPos2);
                    if (!isMasked || !blockState.is(Blocks.AIR)) {
                        if (blockState != level.getBlockState(blockPos3)) {
                            return OptionalInt.empty();
                        }

                        BlockEntity blockEntity = level.getBlockEntity(blockPos2);
                        BlockEntity blockEntity2 = level.getBlockEntity(blockPos3);
                        if (blockEntity != null) {
                            if (blockEntity2 == null) {
                                return OptionalInt.empty();
                            }

                            if (blockEntity2.getType() != blockEntity.getType()) {
                                return OptionalInt.empty();
                            }

                            CompoundTag compoundTag = blockEntity.saveWithoutMetadata();
                            CompoundTag compoundTag2 = blockEntity2.saveWithoutMetadata();
                            if (!compoundTag.equals(compoundTag2)) {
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

    private static RedirectModifier<CommandSourceStack> expandOneToOneEntityRelation(Function<Entity, Optional<Entity>> relation) {
        return context -> {
            CommandSourceStack commandSourceStack = context.getSource();
            Entity entity = commandSourceStack.getEntity();
            return entity == null
                ? List.of()
                : relation.apply(entity)
                    .filter(entityx -> !entityx.isRemoved())
                    .map(entityx -> List.of(commandSourceStack.withEntity(entityx)))
                    .orElse(List.of());
        };
    }

    private static RedirectModifier<CommandSourceStack> expandOneToManyEntityRelation(Function<Entity, Stream<Entity>> relation) {
        return context -> {
            CommandSourceStack commandSourceStack = context.getSource();
            Entity entity = commandSourceStack.getEntity();
            return entity == null ? List.of() : relation.apply(entity).filter(entityx -> !entityx.isRemoved()).map(commandSourceStack::withEntity).toList();
        };
    }

    private static LiteralArgumentBuilder<CommandSourceStack> createRelationOperations(
        CommandNode<CommandSourceStack> node, LiteralArgumentBuilder<CommandSourceStack> argumentBuilder
    ) {
        return argumentBuilder.then(
                Commands.literal("owner")
                    .fork(
                        node,
                        expandOneToOneEntityRelation(
                            entity -> entity instanceof OwnableEntity ownableEntity ? Optional.ofNullable(ownableEntity.getOwner()) : Optional.empty()
                        )
                    )
            )
            .then(
                Commands.literal("leasher")
                    .fork(
                        node, expandOneToOneEntityRelation(entity -> entity instanceof Mob mob ? Optional.ofNullable(mob.getLeashHolder()) : Optional.empty())
                    )
            )
            .then(
                Commands.literal("target")
                    .fork(
                        node,
                        expandOneToOneEntityRelation(
                            entity -> entity instanceof Targeting targeting ? Optional.ofNullable(targeting.getTarget()) : Optional.empty()
                        )
                    )
            )
            .then(
                Commands.literal("attacker")
                    .fork(
                        node,
                        expandOneToOneEntityRelation(
                            entity -> entity instanceof Attackable attackable ? Optional.ofNullable(attackable.getLastAttacker()) : Optional.empty()
                        )
                    )
            )
            .then(Commands.literal("vehicle").fork(node, expandOneToOneEntityRelation(entity -> Optional.ofNullable(entity.getVehicle()))))
            .then(Commands.literal("controller").fork(node, expandOneToOneEntityRelation(entity -> Optional.ofNullable(entity.getControllingPassenger()))))
            .then(
                Commands.literal("origin")
                    .fork(
                        node,
                        expandOneToOneEntityRelation(
                            entity -> entity instanceof TraceableEntity traceableEntity ? Optional.ofNullable(traceableEntity.getOwner()) : Optional.empty()
                        )
                    )
            )
            .then(Commands.literal("passengers").fork(node, expandOneToManyEntityRelation(entity -> entity.getPassengers().stream())));
    }

    private static CommandSourceStack spawnEntityAndRedirect(CommandSourceStack source, Holder.Reference<EntityType<?>> entityType) throws CommandSyntaxException {
        Entity entity = SummonCommand.createEntity(source, entityType, source.getPosition(), new CompoundTag(), true);
        return source.withEntity(entity);
    }

    @FunctionalInterface
    interface CommandNumericPredicate {
        int test(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    @FunctionalInterface
    interface CommandPredicate {
        boolean test(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }
}

