package net.minecraft.server.command;

import com.google.common.base.Joiner;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.ColumnPosArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_04366906;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.dimension.DimensionType;

public class ForceLoadCommand {
    private static final Dynamic2CommandExceptionType TOO_MANY_CHUNKS_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.forceload.toobig", object, object2)
    );
    private static final Dynamic2CommandExceptionType CHUNKS_NOT_TICKING_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.forceload.query.failure", object, object2)
    );
    private static final SimpleCommandExceptionType COULD_NOT_ADD_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.forceload.added.failure")
    );
    private static final SimpleCommandExceptionType COULD_NOT_REMOVE_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.forceload.removed.failure")
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("forceload")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("add")
                        .requires(commandSourceStack -> commandSourceStack.hasPermissions(4))
                        .then(
                            CommandManager.argument("from", ColumnPosArgument.columnPos())
                                .executes(
                                    commandContext -> set(
                                        commandContext.getSource(),
                                        ColumnPosArgument.getColumnPos(commandContext, "from"),
                                        ColumnPosArgument.getColumnPos(commandContext, "from"),
                                        true
                                    )
                                )
                                .then(
                                    CommandManager.argument("to", ColumnPosArgument.columnPos())
                                        .executes(
                                            commandContext -> set(
                                                commandContext.getSource(),
                                                ColumnPosArgument.getColumnPos(commandContext, "from"),
                                                ColumnPosArgument.getColumnPos(commandContext, "to"),
                                                true
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("remove")
                        .requires(commandSourceStack -> commandSourceStack.hasPermissions(4))
                        .then(
                            CommandManager.argument("from", ColumnPosArgument.columnPos())
                                .executes(
                                    commandContext -> set(
                                        commandContext.getSource(),
                                        ColumnPosArgument.getColumnPos(commandContext, "from"),
                                        ColumnPosArgument.getColumnPos(commandContext, "from"),
                                        false
                                    )
                                )
                                .then(
                                    CommandManager.argument("to", ColumnPosArgument.columnPos())
                                        .executes(
                                            commandContext -> set(
                                                commandContext.getSource(),
                                                ColumnPosArgument.getColumnPos(commandContext, "from"),
                                                ColumnPosArgument.getColumnPos(commandContext, "to"),
                                                false
                                            )
                                        )
                                )
                        )
                        .then(CommandManager.literal("all").executes(commandContext -> removeAll(commandContext.getSource())))
                )
                .then(
                    CommandManager.literal("query")
                        .executes(commandContext -> list(commandContext.getSource()))
                        .then(
                            CommandManager.argument("pos", ColumnPosArgument.columnPos())
                                .executes(commandContext -> query(commandContext.getSource(), ColumnPosArgument.getColumnPos(commandContext, "pos")))
                        )
                )
        );
    }

    private static int query(CommandSourceStack commandSourceStack, C_04366906 c_04366906) throws CommandSyntaxException {
        ChunkPos chunkPos = new ChunkPos(c_04366906.f_11982426 >> 4, c_04366906.f_80479636 >> 4);
        DimensionType dimensionType = commandSourceStack.getWorld().getDimension().getType();
        boolean bl = commandSourceStack.getServer().getWorld(dimensionType).m_52868788().contains(chunkPos.toLong());
        if (bl) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.forceload.query.success", chunkPos, dimensionType), false);
            return 1;
        } else {
            throw CHUNKS_NOT_TICKING_EXCEPTION.create(chunkPos, dimensionType);
        }
    }

    private static int list(CommandSourceStack commandSourceStack) {
        DimensionType dimensionType = commandSourceStack.getWorld().getDimension().getType();
        LongSet longSet = commandSourceStack.getServer().getWorld(dimensionType).m_52868788();
        int i = longSet.size();
        if (i > 0) {
            String string = Joiner.on(", ").join(longSet.stream().sorted().map(ChunkPos::new).map(ChunkPos::toString).iterator());
            if (i == 1) {
                commandSourceStack.sendSuccess(new TranslatableText("commands.forceload.list.single", dimensionType, string), false);
            } else {
                commandSourceStack.sendSuccess(new TranslatableText("commands.forceload.list.multiple", i, dimensionType, string), false);
            }
        } else {
            commandSourceStack.sendFailure(new TranslatableText("commands.forceload.added.none", dimensionType));
        }

        return i;
    }

    private static int removeAll(CommandSourceStack commandSourceStack) {
        DimensionType dimensionType = commandSourceStack.getWorld().getDimension().getType();
        ServerWorld serverWorld = commandSourceStack.getServer().getWorld(dimensionType);
        LongSet longSet = serverWorld.m_52868788();
        longSet.forEach(l -> serverWorld.m_91561475(ChunkPos.getX(l), ChunkPos.getZ(l), false));
        commandSourceStack.sendSuccess(new TranslatableText("commands.forceload.removed.all", dimensionType), true);
        return 0;
    }

    private static int set(CommandSourceStack commandSourceStack, C_04366906 c_04366906, C_04366906 c_043669062, boolean bl) throws CommandSyntaxException {
        int i = Math.min(c_04366906.f_11982426, c_043669062.f_11982426);
        int j = Math.min(c_04366906.f_80479636, c_043669062.f_80479636);
        int k = Math.max(c_04366906.f_11982426, c_043669062.f_11982426);
        int l = Math.max(c_04366906.f_80479636, c_043669062.f_80479636);
        if (i >= -30000000 && j >= -30000000 && k < 30000000 && l < 30000000) {
            int m = i >> 4;
            int n = j >> 4;
            int o = k >> 4;
            int p = l >> 4;
            long q = (o - m + 1L) * (p - n + 1L);
            if (q > 256L) {
                throw TOO_MANY_CHUNKS_EXCEPTION.create(256, q);
            }

            DimensionType dimensionType = commandSourceStack.getWorld().getDimension().getType();
            ServerWorld serverWorld = commandSourceStack.getServer().getWorld(dimensionType);
            ChunkPos chunkPos = null;
            int r = 0;

            for (int s = m; s <= o; s++) {
                for (int t = n; t <= p; t++) {
                    boolean bl2 = serverWorld.m_91561475(s, t, bl);
                    if (bl2) {
                        r++;
                        if (chunkPos == null) {
                            chunkPos = new ChunkPos(s, t);
                        }
                    }
                }
            }

            if (r == 0) {
                throw (bl ? COULD_NOT_ADD_EXCEPTION : COULD_NOT_REMOVE_EXCEPTION).create();
            }

            if (r == 1) {
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.forceload." + (bl ? "added" : "removed") + ".single", chunkPos, dimensionType), true
                );
            } else {
                ChunkPos chunkPos2 = new ChunkPos(m, n);
                ChunkPos chunkPos3 = new ChunkPos(o, p);
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.forceload." + (bl ? "added" : "removed") + ".multiple", r, dimensionType, chunkPos2, chunkPos3), true
                );
            }

            return r;
        } else {
            throw BlockPosArgument.OUT_OF_WORLD_EXCEPTION.create();
        }
    }
}

