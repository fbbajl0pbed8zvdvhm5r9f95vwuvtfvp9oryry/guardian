package net.minecraft.server.commands.data;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.Mth;

public class DataCommands {
    private static final SimpleCommandExceptionType ERROR_MERGE_UNCHANGED = new SimpleCommandExceptionType(new TranslatableComponent("commands.data.merge.failed"));
    private static final DynamicCommandExceptionType ERROR_GET_NOT_NUMBER = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.data.get.invalid", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_GET_NON_EXISTENT = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.data.get.unknown", new Object[]{object});
    });
    private static final SimpleCommandExceptionType ERROR_MULTIPLE_TAGS = new SimpleCommandExceptionType(new TranslatableComponent("commands.data.get.multiple"));
    private static final DynamicCommandExceptionType ERROR_EXPECTED_LIST = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.data.modify.expected_list", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.data.modify.expected_object", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_INVALID_INDEX = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.data.modify.invalid_index", new Object[]{object});
    });
    public static final List<Function<String, DataProvider>> ALL_PROVIDERS;
    public static final List<DataProvider> TARGET_PROVIDERS;
    public static final List<DataProvider> SOURCE_PROVIDERS;

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = (LiteralArgumentBuilder)Commands.literal("data").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        });
        Iterator var2 = TARGET_PROVIDERS.iterator();

        while(var2.hasNext()) {
            DataProvider dataProvider = (DataProvider)var2.next();
            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)literalArgumentBuilder.then(dataProvider.wrap(Commands.literal("merge"), (argumentBuilder) -> {
                return argumentBuilder.then(Commands.argument("nbt", CompoundTagArgument.compoundTag()).executes((commandContext) -> {
                    return mergeData((CommandSourceStack)commandContext.getSource(), dataProvider.access(commandContext), CompoundTagArgument.getCompoundTag(commandContext, "nbt"));
                }));
            }))).then(dataProvider.wrap(Commands.literal("get"), (argumentBuilder) -> {
                return argumentBuilder.executes((commandContext) -> {
                    return getData((CommandSourceStack)commandContext.getSource(), dataProvider.access(commandContext));
                }).then(((RequiredArgumentBuilder)Commands.argument("path", NbtPathArgument.nbtPath()).executes((commandContext) -> {
                    return getData((CommandSourceStack)commandContext.getSource(), dataProvider.access(commandContext), NbtPathArgument.getPath(commandContext, "path"));
                })).then(Commands.argument("scale", DoubleArgumentType.doubleArg()).executes((commandContext) -> {
                    return getNumeric((CommandSourceStack)commandContext.getSource(), dataProvider.access(commandContext), NbtPathArgument.getPath(commandContext, "path"), DoubleArgumentType.getDouble(commandContext, "scale"));
                })));
            }))).then(dataProvider.wrap(Commands.literal("remove"), (argumentBuilder) -> {
                return argumentBuilder.then(Commands.argument("path", NbtPathArgument.nbtPath()).executes((commandContext) -> {
                    return removeData((CommandSourceStack)commandContext.getSource(), dataProvider.access(commandContext), NbtPathArgument.getPath(commandContext, "path"));
                }));
            }))).then(decorateModification((argumentBuilder, dataManipulatorDecorator) -> {
                argumentBuilder.then(Commands.literal("insert").then(Commands.argument("index", IntegerArgumentType.integer()).then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    int i = IntegerArgumentType.getInteger(commandContext, "index");
                    return insertAtIndex(i, compoundTag, nbtPath, list);
                })))).then(Commands.literal("prepend").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    return insertAtIndex(0, compoundTag, nbtPath, list);
                }))).then(Commands.literal("append").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    return insertAtIndex(-1, compoundTag, nbtPath, list);
                }))).then(Commands.literal("set").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    Tag var10002 = (Tag)Iterables.getLast(list);
                    Objects.requireNonNull(var10002);
                    return nbtPath.set(compoundTag, (Supplier)(var10002::copy));
                }))).then(Commands.literal("merge").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    Collection<Tag> collection = nbtPath.getOrCreate(compoundTag, CompoundTag::new);
                    int i = 0;

                    CompoundTag compoundTag2;
                    CompoundTag compoundTag3;
                    for(Iterator var6 = collection.iterator(); var6.hasNext(); i += compoundTag3.equals(compoundTag2) ? 0 : 1) {
                        Tag tag = (Tag)var6.next();
                        if (!(tag instanceof CompoundTag)) {
                            throw ERROR_EXPECTED_OBJECT.create(tag);
                        }

                        compoundTag2 = (CompoundTag)tag;
                        compoundTag3 = compoundTag2.copy();
                        Iterator var10 = list.iterator();

                        while(var10.hasNext()) {
                            Tag tag2 = (Tag)var10.next();
                            if (!(tag2 instanceof CompoundTag)) {
                                throw ERROR_EXPECTED_OBJECT.create(tag2);
                            }

                            compoundTag2.merge((CompoundTag)tag2);
                        }
                    }

                    return i;
                })));
            }));
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static int insertAtIndex(int i, CompoundTag compoundTag, NbtPathArgument.NbtPath nbtPath, List<Tag> list) throws CommandSyntaxException {
        Collection<Tag> collection = nbtPath.getOrCreate(compoundTag, ListTag::new);
        int j = 0;

        boolean bl;
        for(Iterator var6 = collection.iterator(); var6.hasNext(); j += bl ? 1 : 0) {
            Tag tag = (Tag)var6.next();
            if (!(tag instanceof CollectionTag)) {
                throw ERROR_EXPECTED_LIST.create(tag);
            }

            bl = false;
            CollectionTag<?> collectionTag = (CollectionTag)tag;
            int k = i < 0 ? collectionTag.size() + i + 1 : i;
            Iterator var11 = list.iterator();

            while(var11.hasNext()) {
                Tag tag2 = (Tag)var11.next();

                try {
                    if (collectionTag.addTag(k, tag2.copy())) {
                        ++k;
                        bl = true;
                    }
                } catch (IndexOutOfBoundsException var14) {
                    throw ERROR_INVALID_INDEX.create(k);
                }
            }
        }

        return j;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> decorateModification(BiConsumer<ArgumentBuilder<CommandSourceStack, ?>, DataManipulatorDecorator> biConsumer) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("modify");
        Iterator var2 = TARGET_PROVIDERS.iterator();

        while(var2.hasNext()) {
            DataProvider dataProvider = (DataProvider)var2.next();
            dataProvider.wrap(literalArgumentBuilder, (argumentBuilder) -> {
                ArgumentBuilder<CommandSourceStack, ?> argumentBuilder2 = Commands.argument("targetPath", NbtPathArgument.nbtPath());
                Iterator var4 = SOURCE_PROVIDERS.iterator();

                while(var4.hasNext()) {
                    DataProvider dataProvider2 = (DataProvider)var4.next();
                    biConsumer.accept(argumentBuilder2, (dataManipulator) -> {
                        return dataProvider2.wrap(Commands.literal("from"), (argumentBuilder) -> {
                            return argumentBuilder.executes((commandContext) -> {
                                List<Tag> list = Collections.singletonList(dataProvider2.access(commandContext).getData());
                                return manipulateData(commandContext, dataProvider, dataManipulator, list);
                            }).then(Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes((commandContext) -> {
                                DataAccessor dataAccessor = dataProvider2.access(commandContext);
                                NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getPath(commandContext, "sourcePath");
                                List<Tag> list = nbtPath.get(dataAccessor.getData());
                                return manipulateData(commandContext, dataProvider, dataManipulator, list);
                            }));
                        });
                    });
                }

                biConsumer.accept(argumentBuilder2, (dataManipulator) -> {
                    return Commands.literal("value").then(Commands.argument("value", NbtTagArgument.nbtTag()).executes((commandContext) -> {
                        List<Tag> list = Collections.singletonList(NbtTagArgument.getNbtTag(commandContext, "value"));
                        return manipulateData(commandContext, dataProvider, dataManipulator, list);
                    }));
                });
                return argumentBuilder.then((ArgumentBuilder)argumentBuilder2);
            });
        }

        return literalArgumentBuilder;
    }

    private static int manipulateData(CommandContext<CommandSourceStack> commandContext, DataProvider dataProvider, DataManipulator dataManipulator, List<Tag> list) throws CommandSyntaxException {
        DataAccessor dataAccessor = dataProvider.access(commandContext);
        NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getPath(commandContext, "targetPath");
        CompoundTag compoundTag = dataAccessor.getData();
        int i = dataManipulator.modify(commandContext, compoundTag, nbtPath, list);
        if (i == 0) {
            throw ERROR_MERGE_UNCHANGED.create();
        } else {
            dataAccessor.setData(compoundTag);
            ((CommandSourceStack)commandContext.getSource()).sendSuccess(dataAccessor.getModifiedSuccess(), true);
            return i;
        }
    }

    private static int removeData(CommandSourceStack commandSourceStack, DataAccessor dataAccessor, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        CompoundTag compoundTag = dataAccessor.getData();
        int i = nbtPath.remove(compoundTag);
        if (i == 0) {
            throw ERROR_MERGE_UNCHANGED.create();
        } else {
            dataAccessor.setData(compoundTag);
            commandSourceStack.sendSuccess(dataAccessor.getModifiedSuccess(), true);
            return i;
        }
    }

    private static Tag getSingleTag(NbtPathArgument.NbtPath nbtPath, DataAccessor dataAccessor) throws CommandSyntaxException {
        Collection<Tag> collection = nbtPath.get(dataAccessor.getData());
        Iterator<Tag> iterator = collection.iterator();
        Tag tag = (Tag)iterator.next();
        if (iterator.hasNext()) {
            throw ERROR_MULTIPLE_TAGS.create();
        } else {
            return tag;
        }
    }

    private static int getData(CommandSourceStack commandSourceStack, DataAccessor dataAccessor, NbtPathArgument.NbtPath nbtPath) throws CommandSyntaxException {
        Tag tag = getSingleTag(nbtPath, dataAccessor);
        int m;
        if (tag instanceof NumericTag) {
            m = Mth.floor(((NumericTag)tag).getAsDouble());
        } else if (tag instanceof CollectionTag) {
            m = ((CollectionTag)tag).size();
        } else if (tag instanceof CompoundTag) {
            m = ((CompoundTag)tag).size();
        } else {
            if (!(tag instanceof StringTag)) {
                throw ERROR_GET_NON_EXISTENT.create(nbtPath.toString());
            }

            m = tag.getAsString().length();
        }

        commandSourceStack.sendSuccess(dataAccessor.getPrintSuccess(tag), false);
        return m;
    }

    private static int getNumeric(CommandSourceStack commandSourceStack, DataAccessor dataAccessor, NbtPathArgument.NbtPath nbtPath, double d) throws CommandSyntaxException {
        Tag tag = getSingleTag(nbtPath, dataAccessor);
        if (!(tag instanceof NumericTag)) {
            throw ERROR_GET_NOT_NUMBER.create(nbtPath.toString());
        } else {
            int i = Mth.floor(((NumericTag)tag).getAsDouble() * d);
            commandSourceStack.sendSuccess(dataAccessor.getPrintSuccess(nbtPath, d, i), false);
            return i;
        }
    }

    private static int getData(CommandSourceStack commandSourceStack, DataAccessor dataAccessor) throws CommandSyntaxException {
        commandSourceStack.sendSuccess(dataAccessor.getPrintSuccess(dataAccessor.getData()), false);
        return 1;
    }

    private static int mergeData(CommandSourceStack commandSourceStack, DataAccessor dataAccessor, CompoundTag compoundTag) throws CommandSyntaxException {
        CompoundTag compoundTag2 = dataAccessor.getData();
        CompoundTag compoundTag3 = compoundTag2.copy().merge(compoundTag);
        if (compoundTag2.equals(compoundTag3)) {
            throw ERROR_MERGE_UNCHANGED.create();
        } else {
            dataAccessor.setData(compoundTag3);
            commandSourceStack.sendSuccess(dataAccessor.getModifiedSuccess(), true);
            return 1;
        }
    }

    static {
        ALL_PROVIDERS = ImmutableList.of(EntityDataAccessor.PROVIDER, BlockDataAccessor.PROVIDER, StorageDataAccessor.PROVIDER);
        TARGET_PROVIDERS = (List)ALL_PROVIDERS.stream().map((function) -> {
            return (DataProvider)function.apply("target");
        }).collect(ImmutableList.toImmutableList());
        SOURCE_PROVIDERS = (List)ALL_PROVIDERS.stream().map((function) -> {
            return (DataProvider)function.apply("source");
        }).collect(ImmutableList.toImmutableList());
    }

    public interface DataProvider {
        DataAccessor access(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;

        ArgumentBuilder<CommandSourceStack, ?> wrap(ArgumentBuilder<CommandSourceStack, ?> var1, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> var2);
    }

    private interface DataManipulator {
        int modify(CommandContext<CommandSourceStack> var1, CompoundTag var2, NbtPathArgument.NbtPath var3, List<Tag> var4) throws CommandSyntaxException;
    }

    private interface DataManipulatorDecorator {
        ArgumentBuilder<CommandSourceStack, ?> create(DataManipulator var1);
    }
}

