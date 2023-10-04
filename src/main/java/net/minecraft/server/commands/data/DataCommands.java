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
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class DataCommands {
    private static final SimpleCommandExceptionType ERROR_MERGE_UNCHANGED = new SimpleCommandExceptionType(Component.translatable("commands.data.merge.failed"));
    private static final DynamicCommandExceptionType ERROR_GET_NOT_NUMBER = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.get.invalid", object);
    });
    private static final DynamicCommandExceptionType ERROR_GET_NON_EXISTENT = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.get.unknown", object);
    });
    private static final SimpleCommandExceptionType ERROR_MULTIPLE_TAGS = new SimpleCommandExceptionType(Component.translatable("commands.data.get.multiple"));
    private static final DynamicCommandExceptionType ERROR_EXPECTED_OBJECT = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.modify.expected_object", object);
    });
    private static final DynamicCommandExceptionType ERROR_EXPECTED_VALUE = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.data.modify.expected_value", object);
    });
    private static final Dynamic2CommandExceptionType ERROR_INVALID_SUBSTRING = new Dynamic2CommandExceptionType((object, object2) -> {
        return Component.translatableEscape("commands.data.modify.invalid_substring", object, object2);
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
                    return nbtPath.insert(IntegerArgumentType.getInteger(commandContext, "index"), compoundTag, list);
                })))).then(Commands.literal("prepend").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    return nbtPath.insert(0, compoundTag, list);
                }))).then(Commands.literal("append").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    return nbtPath.insert(-1, compoundTag, list);
                }))).then(Commands.literal("set").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    return nbtPath.set(compoundTag, (Tag)Iterables.getLast(list));
                }))).then(Commands.literal("merge").then(dataManipulatorDecorator.create((commandContext, compoundTag, nbtPath, list) -> {
                    CompoundTag compoundTag2 = new CompoundTag();
                    Iterator var5 = list.iterator();

                    while(var5.hasNext()) {
                        Tag tag = (Tag)var5.next();
                        if (NbtPathArgument.NbtPath.isTooDeep(tag, 0)) {
                            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                        }

                        if (!(tag instanceof CompoundTag)) {
                            throw ERROR_EXPECTED_OBJECT.create(tag);
                        }

                        CompoundTag compoundTag3 = (CompoundTag)tag;
                        compoundTag2.merge(compoundTag3);
                    }

                    Collection<Tag> collection = nbtPath.getOrCreate(compoundTag, CompoundTag::new);
                    int i = 0;

                    CompoundTag compoundTag5;
                    CompoundTag compoundTag6;
                    for(Iterator var13 = collection.iterator(); var13.hasNext(); i += compoundTag6.equals(compoundTag5) ? 0 : 1) {
                        Tag tag2 = (Tag)var13.next();
                        if (!(tag2 instanceof CompoundTag)) {
                            throw ERROR_EXPECTED_OBJECT.create(tag2);
                        }

                        compoundTag5 = (CompoundTag)tag2;
                        compoundTag6 = compoundTag5.copy();
                        compoundTag5.merge(compoundTag2);
                    }

                    return i;
                })));
            }));
        }

        commandDispatcher.register(literalArgumentBuilder);
    }

    private static String getAsText(Tag tag) throws CommandSyntaxException {
        if (tag.getType().isValue()) {
            return tag.getAsString();
        } else {
            throw ERROR_EXPECTED_VALUE.create(tag);
        }
    }

    private static List<Tag> stringifyTagList(List<Tag> list, StringProcessor stringProcessor) throws CommandSyntaxException {
        List<Tag> list2 = new ArrayList(list.size());
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            Tag tag = (Tag)var3.next();
            String string = getAsText(tag);
            list2.add(StringTag.valueOf(stringProcessor.process(string)));
        }

        return list2;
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
                                return manipulateData(commandContext, dataProvider, dataManipulator, getSingletonSource(commandContext, dataProvider2));
                            }).then(Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes((commandContext) -> {
                                return manipulateData(commandContext, dataProvider, dataManipulator, resolveSourcePath(commandContext, dataProvider2));
                            }));
                        });
                    });
                    biConsumer.accept(argumentBuilder2, (dataManipulator) -> {
                        return dataProvider2.wrap(Commands.literal("string"), (argumentBuilder) -> {
                            return argumentBuilder.executes((commandContext) -> {
                                return manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(getSingletonSource(commandContext, dataProvider2), (string) -> {
                                    return string;
                                }));
                            }).then(((RequiredArgumentBuilder)Commands.argument("sourcePath", NbtPathArgument.nbtPath()).executes((commandContext) -> {
                                return manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(resolveSourcePath(commandContext, dataProvider2), (string) -> {
                                    return string;
                                }));
                            })).then(((RequiredArgumentBuilder)Commands.argument("start", IntegerArgumentType.integer()).executes((commandContext) -> {
                                return manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(resolveSourcePath(commandContext, dataProvider2), (string) -> {
                                    return substring(string, IntegerArgumentType.getInteger(commandContext, "start"));
                                }));
                            })).then(Commands.argument("end", IntegerArgumentType.integer()).executes((commandContext) -> {
                                return manipulateData(commandContext, dataProvider, dataManipulator, stringifyTagList(resolveSourcePath(commandContext, dataProvider2), (string) -> {
                                    return substring(string, IntegerArgumentType.getInteger(commandContext, "start"), IntegerArgumentType.getInteger(commandContext, "end"));
                                }));
                            }))));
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

    private static String validatedSubstring(String string, int i, int j) throws CommandSyntaxException {
        if (i >= 0 && j <= string.length() && i <= j) {
            return string.substring(i, j);
        } else {
            throw ERROR_INVALID_SUBSTRING.create(i, j);
        }
    }

    private static String substring(String string, int i, int j) throws CommandSyntaxException {
        int k = string.length();
        int l = getOffset(i, k);
        int m = getOffset(j, k);
        return validatedSubstring(string, l, m);
    }

    private static String substring(String string, int i) throws CommandSyntaxException {
        int j = string.length();
        return validatedSubstring(string, getOffset(i, j), j);
    }

    private static int getOffset(int i, int j) {
        return i >= 0 ? i : j + i;
    }

    private static List<Tag> getSingletonSource(CommandContext<CommandSourceStack> commandContext, DataProvider dataProvider) throws CommandSyntaxException {
        DataAccessor dataAccessor = dataProvider.access(commandContext);
        return Collections.singletonList(dataAccessor.getData());
    }

    private static List<Tag> resolveSourcePath(CommandContext<CommandSourceStack> commandContext, DataProvider dataProvider) throws CommandSyntaxException {
        DataAccessor dataAccessor = dataProvider.access(commandContext);
        NbtPathArgument.NbtPath nbtPath = NbtPathArgument.getPath(commandContext, "sourcePath");
        return nbtPath.get(dataAccessor.getData());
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
            ((CommandSourceStack)commandContext.getSource()).sendSuccess(() -> {
                return dataAccessor.getModifiedSuccess();
            }, true);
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
            commandSourceStack.sendSuccess(() -> {
                return dataAccessor.getModifiedSuccess();
            }, true);
            return i;
        }
    }

    public static Tag getSingleTag(NbtPathArgument.NbtPath nbtPath, DataAccessor dataAccessor) throws CommandSyntaxException {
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

        commandSourceStack.sendSuccess(() -> {
            return dataAccessor.getPrintSuccess(tag);
        }, false);
        return m;
    }

    private static int getNumeric(CommandSourceStack commandSourceStack, DataAccessor dataAccessor, NbtPathArgument.NbtPath nbtPath, double d) throws CommandSyntaxException {
        Tag tag = getSingleTag(nbtPath, dataAccessor);
        if (!(tag instanceof NumericTag)) {
            throw ERROR_GET_NOT_NUMBER.create(nbtPath.toString());
        } else {
            int i = Mth.floor(((NumericTag)tag).getAsDouble() * d);
            commandSourceStack.sendSuccess(() -> {
                return dataAccessor.getPrintSuccess(nbtPath, d, i);
            }, false);
            return i;
        }
    }

    private static int getData(CommandSourceStack commandSourceStack, DataAccessor dataAccessor) throws CommandSyntaxException {
        CompoundTag compoundTag = dataAccessor.getData();
        commandSourceStack.sendSuccess(() -> {
            return dataAccessor.getPrintSuccess(compoundTag);
        }, false);
        return 1;
    }

    private static int mergeData(CommandSourceStack commandSourceStack, DataAccessor dataAccessor, CompoundTag compoundTag) throws CommandSyntaxException {
        CompoundTag compoundTag2 = dataAccessor.getData();
        if (NbtPathArgument.NbtPath.isTooDeep(compoundTag, 0)) {
            throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
        } else {
            CompoundTag compoundTag3 = compoundTag2.copy().merge(compoundTag);
            if (compoundTag2.equals(compoundTag3)) {
                throw ERROR_MERGE_UNCHANGED.create();
            } else {
                dataAccessor.setData(compoundTag3);
                commandSourceStack.sendSuccess(() -> {
                    return dataAccessor.getModifiedSuccess();
                }, true);
                return 1;
            }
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

    @FunctionalInterface
    interface StringProcessor {
        String process(String var1) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface DataManipulator {
        int modify(CommandContext<CommandSourceStack> var1, CompoundTag var2, NbtPathArgument.NbtPath var3, List<Tag> var4) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface DataManipulatorDecorator {
        ArgumentBuilder<CommandSourceStack, ?> create(DataManipulator var1);
    }
}

