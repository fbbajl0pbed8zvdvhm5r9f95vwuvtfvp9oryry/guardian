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
import net.minecraft.unmapped.C_33684738;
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
    private static final SimpleCommandExceptionType f_40970150 = new SimpleCommandExceptionType(new TranslatableText("commands.data.get.multiple"));
    private static final DynamicCommandExceptionType f_39343543 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.modify.expected_list", object)
    );
    private static final DynamicCommandExceptionType f_27653618 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.data.modify.expected_object", object)
    );
    public static final List<Function<String, DataCommand.DataSource>> f_14491126 = ImmutableList.of(EntityDataAccess.SOURCE, BlockDataAccess.SOURCE);
    public static final List<DataCommand.DataSource> f_65499145 = f_14491126.stream()
        .map(function -> function.apply("target"))
        .collect(ImmutableList.toImmutableList());
    public static final List<DataCommand.DataSource> f_68976384 = f_14491126.stream()
        .map(function -> function.apply("source"))
        .collect(ImmutableList.toImmutableList());

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("data")
            .requires(commandSourceStack -> commandSourceStack.hasPermissions(2));

        for (DataCommand.DataSource dataSource : f_65499145) {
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
                    m_46480281(
                        (argumentBuilder, c_96001417) -> argumentBuilder.then(
                                CommandManager.literal("insert")
                                    .then(
                                        CommandManager.literal("before")
                                            .then(
                                                CommandManager.argument("index", IntegerArgumentType.integer())
                                                    .then(c_96001417.m_79633592((commandContext, nbtCompound, nbtPath, list) -> {
                                                        int i = IntegerArgumentType.getInteger(commandContext, "index");
                                                        return m_42833277(i, false, nbtCompound, nbtPath, list);
                                                    }))
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("after")
                                            .then(
                                                CommandManager.argument("index", IntegerArgumentType.integer())
                                                    .then(c_96001417.m_79633592((commandContext, nbtCompound, nbtPath, list) -> {
                                                        int i = IntegerArgumentType.getInteger(commandContext, "index");
                                                        return m_42833277(i, true, nbtCompound, nbtPath, list);
                                                    }))
                                            )
                                    )
                            )
                            .then(
                                CommandManager.literal("prepend")
                                    .then(
                                        c_96001417.m_79633592((commandContext, nbtCompound, nbtPath, list) -> m_42833277(0, false, nbtCompound, nbtPath, list))
                                    )
                            )
                            .then(
                                CommandManager.literal("append")
                                    .then(
                                        c_96001417.m_79633592((commandContext, nbtCompound, nbtPath, list) -> m_42833277(-1, true, nbtCompound, nbtPath, list))
                                    )
                            )
                            .then(
                                CommandManager.literal("set")
                                    .then(
                                        c_96001417.m_79633592(
                                            (commandContext, nbtCompound, nbtPath, list) -> nbtPath.getOrCreate(nbtCompound, Iterables.getLast(list).copy())
                                        )
                                    )
                            )
                            .then(CommandManager.literal("merge").then(c_96001417.m_79633592((commandContext, nbtCompound, nbtPath, list) -> {
                                Collection<NbtElement> collection = nbtPath.m_37868442(nbtCompound, NbtCompound::new);

                                for (NbtElement nbtElement : collection) {
                                    if (!(nbtElement instanceof NbtCompound)) {
                                        throw f_27653618.create(nbtElement);
                                    }

                                    NbtCompound nbtCompound2 = (NbtCompound)nbtElement;

                                    for (NbtElement nbtElement2 : list) {
                                        if (!(nbtElement2 instanceof NbtCompound)) {
                                            throw f_27653618.create(nbtElement2);
                                        }

                                        nbtCompound2.merge((NbtCompound)nbtElement2);
                                    }
                                }

                                return collection.size();
                            })))
                    )
                );
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    public static int m_42833277(int i, boolean bl, NbtCompound nbtCompound, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException {
        Collection<NbtElement> collection = nbtPath.m_37868442(nbtCompound, NbtList::new);

        for (NbtElement nbtElement : collection) {
            if (!(nbtElement instanceof NbtCollection)) {
                throw f_39343543.create(nbtElement);
            }

            NbtCollection<?> nbtCollection = (NbtCollection<?>)nbtElement;
            int j = (i < 0 ? nbtCollection.size() + i : i) + (bl ? 1 : 0);

            for (NbtElement nbtElement2 : list) {
                nbtCollection.addUnchecked(j, nbtElement2.copy());
            }
        }

        return collection.size();
    }

    private static ArgumentBuilder<CommandSourceStack, ?> m_46480281(BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataCommand.C_96001417> biConsumer) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("modify");

        for (DataCommand.DataSource dataSource : f_65499145) {
            dataSource.wrap(
                literalArgumentBuilder,
                argumentBuilder -> {
                    ArgumentBuilder<CommandSourceStack, ?> argumentBuilder2 = CommandManager.argument("targetPath", NbtPathArgument.nbtPath());

                    for (DataCommand.DataSource dataSource2 : f_68976384) {
                        biConsumer.accept(
                            argumentBuilder2,
                            c_04988990 -> dataSource2.wrap(CommandManager.literal("from"), argumentBuilderx -> argumentBuilderx.executes(commandContext -> {
                                List<NbtElement> list = Collections.singletonList(dataSource2.get(commandContext).getData());
                                return m_36590362(commandContext, dataSource, c_04988990, list);
                            }).then(CommandManager.argument("sourcePath", NbtPathArgument.nbtPath()).executes(commandContext -> {
                                DataAccess dataAccess = dataSource2.get(commandContext);
                                NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getNbtPath(commandContext, "sourcePath");
                                List<NbtElement> list = nbtPath.m_62053170(dataAccess.getData());
                                return m_36590362(commandContext, dataSource, c_04988990, list);
                            })))
                        );
                    }

                    biConsumer.accept(
                        argumentBuilder2,
                        c_04988990 -> CommandManager.literal("value")
                            .then(CommandManager.argument("value", C_33684738.m_95644536()).executes(commandContext -> {
                                List<NbtElement> list = Collections.singletonList(C_33684738.m_43275321(commandContext, "value"));
                                return m_36590362(commandContext, dataSource, c_04988990, list);
                            }))
                    );
                    return argumentBuilder.then(argumentBuilder2);
                }
            );
        }

        return literalArgumentBuilder;
    }

    private static int m_36590362(
        CommandContext<CommandSourceStack> commandContext, DataCommand.DataSource dataSource, DataCommand.C_04988990 c_04988990, List<NbtElement> list
    ) throws CommandSyntaxException {
        DataAccess dataAccess = dataSource.get(commandContext);
        NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getNbtPath(commandContext, "targetPath");
        NbtCompound nbtCompound = dataAccess.getData();
        NbtCompound nbtCompound2 = nbtCompound.copy();
        int i = c_04988990.m_56196536(commandContext, nbtCompound2, nbtPath, list);
        if (nbtCompound.equals(nbtCompound2)) {
            throw DATA_MERGE_FAILED_EXCEPTION.create();
        }

        dataAccess.setData(nbtCompound2);
        commandContext.getSource().sendSuccess(dataAccess.getSuccessForModified(), true);
        return i;
    }

    private static int remove(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        NbtCompound nbtCompound = dataAccess.getData();
        NbtCompound nbtCompound2 = nbtCompound.copy();
        int i = nbtPath.remove(nbtCompound);
        if (nbtCompound2.equals(nbtCompound)) {
            throw DATA_MERGE_FAILED_EXCEPTION.create();
        }

        dataAccess.setData(nbtCompound);
        commandSourceStack.sendSuccess(dataAccess.getSuccessForModified(), true);
        return i;
    }

    private static NbtElement m_30477197(NbtPathArgument.NbtPath nbtPath, DataAccess dataAccess) throws CommandSyntaxException {
        Collection<NbtElement> collection = nbtPath.m_62053170(dataAccess.getData());
        Iterator<NbtElement> iterator = collection.iterator();
        NbtElement nbtElement = iterator.next();
        if (iterator.hasNext()) {
            throw f_40970150.create();
        } else {
            return nbtElement;
        }
    }

    private static int get(CommandSourceStack commandSourceStack, DataAccess dataAccess, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        NbtElement nbtElement = m_30477197(nbtPath, dataAccess);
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
        NbtElement nbtElement = m_30477197(nbtPath, dataAccess);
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

    interface C_04988990 {
        int m_56196536(CommandContext<CommandSourceStack> commandContext, NbtCompound nbtCompound, NbtPathArgument.NbtPath nbtPath, List<NbtElement> list) throws CommandSyntaxException;
    }

    interface C_96001417 {
        ArgumentBuilder<CommandSourceStack, ?> m_79633592(DataCommand.C_04988990 c_04988990);
    }

    public interface DataSource {
        DataAccess get(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;

        ArgumentBuilder<CommandSourceStack, ?> wrap(
            ArgumentBuilder<CommandSourceStack, ?> argumentBuilder,
            Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function
        );
    }
}

