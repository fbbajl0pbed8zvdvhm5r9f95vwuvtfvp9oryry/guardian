package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ChatSerializer;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.level.LevelProperties;

public class class_4412 {
    private static final DynamicCommandExceptionType field_21715 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.datapack.unknown", object)
    );
    private static final DynamicCommandExceptionType field_21716 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.datapack.enable.failed", object)
    );
    private static final DynamicCommandExceptionType field_21717 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.datapack.disable.failed", object)
    );
    private static final SuggestionProvider<class_3915> field_21718 = (commandContext, suggestionsBuilder) -> class_3965.method_17573(
        commandContext.getSource()
            .method_17473()
            .method_20327()
            .method_21354()
            .stream()
            .map(class_4465::method_21365)
            .map(StringArgumentType::escapeIfRequired),
        suggestionsBuilder
    );
    private static final SuggestionProvider<class_3915> field_21719 = (commandContext, suggestionsBuilder) -> class_3965.method_17573(
        commandContext.getSource()
            .method_17473()
            .method_20327()
            .method_21353()
            .stream()
            .map(class_4465::method_21365)
            .map(StringArgumentType::escapeIfRequired),
        suggestionsBuilder
    );

    public static void method_20612(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("datapack")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17529("enable")
                        .then(
                            CommandManager.method_17530("name", StringArgumentType.string())
                                .suggests(field_21719)
                                .executes(
                                    commandContext -> method_20610(
                                        commandContext.getSource(),
                                        method_20615(commandContext, "name", true),
                                        (list, lvt1) -> lvt1.method_21368().method_21370(list, lvt1, lvt0 -> lvt0, false)
                                    )
                                )
                                .then(
                                    CommandManager.method_17529("after")
                                        .then(
                                            CommandManager.method_17530("existing", StringArgumentType.string())
                                                .suggests(field_21718)
                                                .executes(
                                                    commandContext -> method_20610(
                                                        commandContext.getSource(),
                                                        method_20615(commandContext, "name", true),
                                                        (list, lvt2) -> list.add(list.indexOf(method_20615(commandContext, "existing", false)) + 1, lvt2)
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("before")
                                        .then(
                                            CommandManager.method_17530("existing", StringArgumentType.string())
                                                .suggests(field_21718)
                                                .executes(
                                                    commandContext -> method_20610(
                                                        commandContext.getSource(),
                                                        method_20615(commandContext, "name", true),
                                                        (list, lvt2) -> list.add(list.indexOf(method_20615(commandContext, "existing", false)), lvt2)
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("last")
                                        .executes(
                                            commandContext -> method_20610(commandContext.getSource(), method_20615(commandContext, "name", true), List::add)
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("first")
                                        .executes(
                                            commandContext -> method_20610(
                                                commandContext.getSource(), method_20615(commandContext, "name", true), (list, lvt1) -> list.add(0, lvt1)
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.method_17529("disable")
                        .then(
                            CommandManager.method_17530("name", StringArgumentType.string())
                                .suggests(field_21718)
                                .executes(commandContext -> method_20609(commandContext.getSource(), method_20615(commandContext, "name", false)))
                        )
                )
                .then(
                    CommandManager.method_17529("list")
                        .executes(commandContext -> method_20608(commandContext.getSource()))
                        .then(CommandManager.method_17529("available").executes(commandContext -> method_20620(commandContext.getSource())))
                        .then(CommandManager.method_17529("enabled").executes(commandContext -> method_20628(commandContext.getSource())))
                )
        );
    }

    private static int method_20610(class_3915 lvt0, class_4465 lvt1, class_4412.class_4413 lvt2) throws CommandSyntaxException {
        class_4462<class_4465> lvt3 = lvt0.method_17473().method_20327();
        List<class_4465> list = Lists.newArrayList(lvt3.method_21354());
        lvt2.apply(list, lvt1);
        lvt3.method_21349(list);
        LevelProperties levelProperties = lvt0.method_17473().method_20312(DimensionType.OVERWORLD).method_3588();
        levelProperties.method_17952().clear();
        lvt3.method_21354().forEach(lvt1x -> levelProperties.method_17952().add(lvt1x.method_21365()));
        levelProperties.method_17951().remove(lvt1.method_21365());
        lvt0.method_17459(new TranslatableText("commands.datapack.enable.success", lvt1.method_21360(true)), true);
        lvt0.method_17473().method_14912();
        return lvt3.method_21354().size();
    }

    private static int method_20609(class_3915 lvt0, class_4465 lvt1) {
        class_4462<class_4465> lvt2 = lvt0.method_17473().method_20327();
        List<class_4465> list = Lists.newArrayList(lvt2.method_21354());
        list.remove(lvt1);
        lvt2.method_21349(list);
        LevelProperties levelProperties = lvt0.method_17473().method_20312(DimensionType.OVERWORLD).method_3588();
        levelProperties.method_17952().clear();
        lvt2.method_21354().forEach(lvt1x -> levelProperties.method_17952().add(lvt1x.method_21365()));
        levelProperties.method_17951().add(lvt1.method_21365());
        lvt0.method_17459(new TranslatableText("commands.datapack.disable.success", lvt1.method_21360(true)), true);
        lvt0.method_17473().method_14912();
        return lvt2.method_21354().size();
    }

    private static int method_20608(class_3915 lvt0) {
        return method_20628(lvt0) + method_20620(lvt0);
    }

    private static int method_20620(class_3915 lvt0) {
        class_4462<class_4465> lvt1 = lvt0.method_17473().method_20327();
        if (lvt1.method_21353().isEmpty()) {
            lvt0.method_17459(new TranslatableText("commands.datapack.list.available.none"), false);
        } else {
            lvt0.method_17459(
                new TranslatableText(
                    "commands.datapack.list.available.success",
                    lvt1.method_21353().size(),
                    ChatSerializer.method_20193(lvt1.method_21353(), lvt0x -> lvt0x.method_21360(false))
                ),
                false
            );
        }

        return lvt1.method_21353().size();
    }

    private static int method_20628(class_3915 lvt0) {
        class_4462<class_4465> lvt1 = lvt0.method_17473().method_20327();
        if (lvt1.method_21354().isEmpty()) {
            lvt0.method_17459(new TranslatableText("commands.datapack.list.enabled.none"), false);
        } else {
            lvt0.method_17459(
                new TranslatableText(
                    "commands.datapack.list.enabled.success",
                    lvt1.method_21354().size(),
                    ChatSerializer.method_20193(lvt1.method_21354(), lvt0x -> lvt0x.method_21360(true))
                ),
                false
            );
        }

        return lvt1.method_21354().size();
    }

    private static class_4465 method_20615(CommandContext<class_3915> commandContext, String string, boolean bl) throws CommandSyntaxException {
        String string2 = StringArgumentType.getString(commandContext, string);
        class_4462<class_4465> lvt4 = commandContext.getSource().method_17473().method_20327();
        class_4465 lvt5 = lvt4.method_21348(string2);
        if (lvt5 == null) {
            throw field_21715.create(string2);
        } else {
            boolean bl2 = lvt4.method_21354().contains(lvt5);
            if (bl && bl2) {
                throw field_21716.create(string2);
            } else if (!bl && !bl2) {
                throw field_21717.create(string2);
            } else {
                return lvt5;
            }
        }
    }

    interface class_4413 {
        void apply(List<class_4465> list, class_4465 var2) throws CommandSyntaxException;
    }
}

