package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import java.util.function.Function;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtNumber;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.MathHelper;

public class DataCommand {
    private static final SimpleCommandExceptionType DATA_MERGE_FAILED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.data.merge.failed", "Nothing changed!"
    );
    private static final ParameterizedCommandExceptionType INVALID_DATA_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.data.get.invalid", "Can't get ${path}, only numeric tags are allowed", "path"
    );
    public static final List<DataCommand.DataSource> DATA_SOURCES = Lists.newArrayList();

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("data")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));

        for (DataCommand.DataSource dataSource : DATA_SOURCES) {
            literalArgumentBuilder.then(
                    dataSource.wrap(
                        CommandManager.literal("merge"),
                        argumentBuilder -> argumentBuilder.then(
                            CommandManager.argument("nbt", NbtCompoundArgument.nbtCompound())
                                .executes(
                                    commandContext -> merge(
                                        commandContext.getSource(), dataSource.get(commandContext), NbtCompoundArgument.getNbtCompound(commandContext, "nbt")
                                    )
                                )
                        )
                    )
                )
                .then(
                    dataSource.wrap(
                        CommandManager.literal("get"),
                        argumentBuilder -> argumentBuilder.executes(commandContext -> get(commandContext.getSource(), dataSource.get(commandContext)))
                            .then(
                                CommandManager.argument("path", NbtPathArgument.nbtPath())
                                    .executes(
                                        commandContext -> getScaled(
                                            commandContext.getSource(), dataSource.get(commandContext), NbtPathArgument.getNbtPath(commandContext, "path"), 1.0
                                        )
                                    )
                                    .then(
                                        CommandManager.argument("scale", FloatArgumentType.floatArg())
                                            .executes(
                                                commandContext -> getScaled(
                                                    commandContext.getSource(),
                                                    dataSource.get(commandContext),
                                                    NbtPathArgument.getNbtPath(commandContext, "path"),
                                                    FloatArgumentType.getFloat(commandContext, "scale")
                                                )
                                            )
                                    )
                            )
                    )
                )
                .then(
                    dataSource.wrap(
                        CommandManager.literal("remove"),
                        argumentBuilder -> argumentBuilder.then(
                            CommandManager.argument("path", NbtPathArgument.nbtPath())
                                .executes(
                                    commandContext -> remove(
                                        commandContext.getSource(), dataSource.get(commandContext), NbtPathArgument.getNbtPath(commandContext, "path")
                                    )
                                )
                        )
                    )
                );
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static int remove(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        NbtCompound nbtCompound = dataAccess.getData();
        NbtCompound nbtCompound2 = nbtCompound.copy();
        nbtPath.remove(nbtCompound);
        if (nbtCompound2.equals(nbtCompound)) {
            throw DATA_MERGE_FAILED_EXCEPTION.create();
        }

        dataAccess.setData(nbtCompound);
        commandSourceStack.sendSuccess(dataAccess.getSuccessForModified(), true);
        return 1;
    }

    private static int getScaled(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath, double d) throws CommandSyntaxException {
        NbtElement nbtElement = nbtPath.get(dataAccess.getData());
        if (!(nbtElement instanceof NbtNumber)) {
            throw INVALID_DATA_EXCEPTION.create(nbtPath.toString());
        }

        int i = MathHelper.floor(((NbtNumber)nbtElement).getDouble() * d);
        commandSourceStack.sendSuccess(dataAccess.getSuccessForPrint(nbtPath, d, i), false);
        return i;
    }

    private static int get(CommandSourceStack commandSourceStack, DataAccess dataAccess) throws CommandSyntaxException {
        commandSourceStack.sendSuccess(dataAccess.getSuccessForPrint(dataAccess.getData()), false);
        return 1;
    }

    private static int merge(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtCompound nbtCompound) throws CommandSyntaxException {
        NbtCompound nbtCompound2 = dataAccess.getData();
        NbtCompound nbtCompound3 = nbtCompound2.copy().merge(nbtCompound);
        if (nbtCompound2.equals(nbtCompound3)) {
            throw DATA_MERGE_FAILED_EXCEPTION.create();
        }

        dataAccess.setData(nbtCompound3);
        commandSourceStack.sendSuccess(dataAccess.getSuccessForModified(), true);
        return 1;
    }

    static {
        DATA_SOURCES.add(EntityDataAccess.SOURCE);
        DATA_SOURCES.add(BlockDataAccess.SOURCE);
    }

    public interface DataSource {
        DataAccess get(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;

        ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> argumentBuilder,
            Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function
        );
    }
}

