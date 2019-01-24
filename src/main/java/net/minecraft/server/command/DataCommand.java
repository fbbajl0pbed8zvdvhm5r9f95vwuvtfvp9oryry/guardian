package net.minecraft.server.command;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.nbt.NbtCollection;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtNumber;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_1429787;
import net.minecraft.util.math.MathHelper;

public class DataCommand {
    private static final SimpleCommandExceptionType DATA_MERGE_FAILED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.data.merge.failed")
    );
    private static final DynamicCommandExceptionType INVALID_DATA_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.get.invalid", object)
    );
    private static final DynamicCommandExceptionType UNKNOWN_DATA_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.get.unknown", object)
    );
    private static final SimpleCommandExceptionType f_3636752 = new SimpleCommandExceptionType(new TranslatableText("commands.data.get.multiple"));
    private static final DynamicCommandExceptionType f_5703306 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.modify.expected_list", object)
    );
    private static final DynamicCommandExceptionType f_9446490 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.modify.expected_object", object)
    );
    private static final DynamicCommandExceptionType f_4687382 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.modify.invalid_index", object)
    );
    public static final List<Function<String, DataCommand.DataSource>> f_7593588 = ImmutableList.of(EntityDataAccess.SOURCE, BlockDataAccess.SOURCE);
    public static final List<DataCommand.DataSource> f_1033017 = f_7593588.stream()
        .map(function -> function.apply("target"))
        .collect(ImmutableList.toImmutableList());
    public static final List<DataCommand.DataSource> f_7271081 = f_7593588.stream()
        .map(function -> function.apply("source"))
        .collect(ImmutableList.toImmutableList());

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("data")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));

        for (DataCommand.DataSource dataSource : f_1033017) {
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
                                        commandContext -> get(
                                            commandContext.getSource(), dataSource.get(commandContext), NbtPathArgument.getNbtPath(commandContext, "path")
                                        )
                                    )
                                    .then(
                                        CommandManager.argument("scale", DoubleArgumentType.doubleArg())
                                            .executes(
                                                commandContext -> getScaled(
                                                    commandContext.getSource(),
                                                    dataSource.get(commandContext),
                                                    NbtPathArgument.getNbtPath(commandContext, "path"),
                                                    DoubleArgumentType.getDouble(commandContext, "scale")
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
                )
                .then(
                    m_5522434(
                        (argumentBuilder, c_4872891) -> argumentBuilder.then(
                                CommandManager.literal("insert")
                                    .then(
                                        CommandManager.argument("index", IntegerArgumentType.integer())
                                            .then(c_4872891.create((commandContext, nbtCompound, nbtPath, list) -> {
                                                int i = IntegerArgumentType.getInteger(commandContext, "index");
                                                return m_3293149(i, nbtCompound, nbtPath, list);
                                            }))
                                    )
                            )
                            .then(
                                CommandManager.literal("prepend")
                                    .then(c_4872891.create((commandContext, nbtCompound, nbtPath, list) -> m_3293149(0, nbtCompound, nbtPath, list)))
                            )
                            .then(
                                CommandManager.literal("append")
                                    .then(c_4872891.create((commandContext, nbtCompound, nbtPath, list) -> m_3293149(-1, nbtCompound, nbtPath, list)))
                            )
                            .then(
                                CommandManager.literal("set")
                                    .then(
                                        c_4872891.create(
                                            (commandContext, nbtCompound, nbtPath, list) -> nbtPath.getOrCreate(nbtCompound, Iterables.getLast(list)::copy)
                                        )
                                    )
                            )
                            .then(CommandManager.literal("merge").then(c_4872891.create((commandContext, nbtCompound, nbtPath, list) -> {
                                Collection<NbtElement> collection = nbtPath.m_7147142(nbtCompound, NbtCompound::new);
                                int i = 0;

                                for (NbtElement nbtElement : collection) {
                                    if (!(nbtElement instanceof NbtCompound)) {
                                        throw f_9446490.create(nbtElement);
                                    }

                                    NbtCompound nbtCompound2 = (NbtCompound)nbtElement;
                                    NbtCompound nbtCompound3 = nbtCompound2.copy();

                                    for (NbtElement nbtElement2 : list) {
                                        if (!(nbtElement2 instanceof NbtCompound)) {
                                            throw f_9446490.create(nbtElement2);
                                        }

                                        nbtCompound2.merge((NbtCompound)nbtElement2);
                                    }

                                    i += nbtCompound3.equals(nbtCompound2) ? 0 : 1;
                                }

                                return i;
                            })))
                    )
                );
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static int m_3293149(int i, NbtCompound nbtCompound, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
        Collection<NbtElement> collection = nbtPath.m_7147142(nbtCompound, NbtList::new);
        int j = 0;

        for (NbtElement nbtElement : collection) {
            if (!(nbtElement instanceof NbtCollection)) {
                throw f_5703306.create(nbtElement);
            }

            boolean bl = false;
            NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
            int k = i < 0 ? nbtCollection.size() + i + 1 : i;

            for (NbtElement nbtElement2 : list) {
                try {
                    if (nbtCollection.addUnchecked(k, nbtElement2.copy())) {
                        k++;
                        bl = true;
                    }
                } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    throw f_4687382.create(k);
                }
            }

            j += bl ? 1 : 0;
        }

        return j;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> m_5522434(BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataCommand.C_4872891> biConsumer) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("modify");

        for (DataCommand.DataSource dataSource : f_1033017) {
            dataSource.wrap(
                literalArgumentBuilder,
                argumentBuilder -> {
                    ArgumentBuilder<CommandSourceStack, ?> argumentBuilder2 = CommandManager.argument("targetPath", NbtPathArgument.nbtPath());

                    for (DataCommand.DataSource dataSource2 : f_7271081) {
                        biConsumer.accept(
                            argumentBuilder2,
                            c_4147388 -> dataSource2.wrap(CommandManager.literal("from"), argumentBuilderx -> argumentBuilderx.executes(commandContext -> {
                                List<NbtElement> list = Collections.singletonList(dataSource2.get(commandContext).getData());
                                return m_9989069(commandContext, dataSource, c_4147388, list);
                            }).then(CommandManager.argument("sourcePath", NbtPathArgument.nbtPath()).executes(commandContext -> {
                                DataAccess dataAccess = dataSource2.get(commandContext);
                                NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getNbtPath(commandContext, "sourcePath");
                                List<NbtElement> list = nbtPath.m_3916673(dataAccess.getData());
                                return m_9989069(commandContext, dataSource, c_4147388, list);
                            })))
                        );
                    }

                    biConsumer.accept(
                        argumentBuilder2,
                        c_4147388 -> (LiteralArgumentBuilder)CommandManager.literal("value")
                            .then(CommandManager.argument("value", C_1429787.m_5336543()).executes(commandContext -> {
                                List<NbtElement> list = Collections.singletonList(C_1429787.m_3016514(commandContext, "value"));
                                return m_9989069(commandContext, dataSource, c_4147388, list);
                            }))
                    );
                    return argumentBuilder.then(argumentBuilder2);
                }
            );
        }

        return literalArgumentBuilder;
    }

    private static int m_9989069(
        CommandContext<CommandSourceStack> commandContext, DataCommand.DataSource dataSource, DataCommand.C_4147388 c_4147388, List<NbtElement> list
    ) throws CommandSyntaxException {
        DataAccess dataAccess = dataSource.get(commandContext);
        NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getNbtPath(commandContext, "targetPath");
        NbtCompound nbtCompound = dataAccess.getData();
        int i = c_4147388.modify(commandContext, nbtCompound, nbtPath, list);
        if (i == 0) {
            throw DATA_MERGE_FAILED_EXCEPTION.create();
        }

        dataAccess.setData(nbtCompound);
        commandContext.getSource().sendSuccess(dataAccess.getSuccessForModified(), true);
        return i;
    }

    private static int remove(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        NbtCompound nbtCompound = dataAccess.getData();
        int i = nbtPath.remove(nbtCompound);
        if (i == 0) {
            throw DATA_MERGE_FAILED_EXCEPTION.create();
        }

        dataAccess.setData(nbtCompound);
        commandSourceStack.sendSuccess(dataAccess.getSuccessForModified(), true);
        return i;
    }

    private static NbtElement m_5080914(NbtPathArgument.NbtPath nbtPath, DataAccess dataAccess) throws CommandSyntaxException {
        Collection<NbtElement> collection = nbtPath.m_3916673(dataAccess.getData());
        Iterator<NbtElement> iterator = collection.iterator();
        NbtElement nbtElement = iterator.next();
        if (iterator.hasNext()) {
            throw f_3636752.create();
        } else {
            return nbtElement;
        }
    }

    private static int get(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        NbtElement nbtElement = m_5080914(nbtPath, dataAccess);
        int i;
        if (nbtElement instanceof NbtNumber) {
            i = MathHelper.floor(((NbtNumber)nbtElement).getDouble());
        } else if (nbtElement instanceof NbtCollection) {
            i = ((NbtCollection)nbtElement).size();
        } else if (nbtElement instanceof NbtCompound) {
            i = ((NbtCompound)nbtElement).getSize();
        } else {
            if (!(nbtElement instanceof NbtString)) {
                throw UNKNOWN_DATA_EXCEPTION.create(nbtPath.toString());
            }

            i = nbtElement.asString().length();
        }

        commandSourceStack.sendSuccess(dataAccess.getSuccessForPrint(nbtElement), false);
        return i;
    }

    private static int getScaled(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath, double d) throws CommandSyntaxException {
        NbtElement nbtElement = m_5080914(nbtPath, dataAccess);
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

    interface C_4147388 {
        int modify(CommandContext<CommandSourceStack> commandContext, NbtCompound nbtCompound, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException;
    }

    interface C_4872891 {
        ArgumentBuilder<CommandSourceStack, ?> create(DataCommand.C_4147388 c_4147388);
    }

    public interface DataSource {
        DataAccess get(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;

        ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> argumentBuilder,
            Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function
        );
    }
}

