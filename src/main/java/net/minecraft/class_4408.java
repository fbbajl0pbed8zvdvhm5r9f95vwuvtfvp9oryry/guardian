package net.minecraft;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ChatSerializer;
import net.minecraft.util.Identifier;

public class class_4408 {
    private static final DynamicCommandExceptionType field_21694 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.bossbar.create.failed", object)
    );
    private static final DynamicCommandExceptionType field_21695 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.bossbar.unknown", object)
    );
    private static final SimpleCommandExceptionType field_21696 = new SimpleCommandExceptionType(new TranslatableText("commands.bossbar.set.players.unchanged"));
    private static final SimpleCommandExceptionType field_21697 = new SimpleCommandExceptionType(new TranslatableText("commands.bossbar.set.name.unchanged"));
    private static final SimpleCommandExceptionType field_21698 = new SimpleCommandExceptionType(new TranslatableText("commands.bossbar.set.color.unchanged"));
    private static final SimpleCommandExceptionType field_21699 = new SimpleCommandExceptionType(new TranslatableText("commands.bossbar.set.style.unchanged"));
    private static final SimpleCommandExceptionType field_21700 = new SimpleCommandExceptionType(new TranslatableText("commands.bossbar.set.value.unchanged"));
    private static final SimpleCommandExceptionType field_21701 = new SimpleCommandExceptionType(new TranslatableText("commands.bossbar.set.max.unchanged"));
    private static final SimpleCommandExceptionType field_21702 = new SimpleCommandExceptionType(
        new TranslatableText("commands.bossbar.set.visibility.unchanged.hidden")
    );
    private static final SimpleCommandExceptionType field_21703 = new SimpleCommandExceptionType(
        new TranslatableText("commands.bossbar.set.visibility.unchanged.visible")
    );
    public static final SuggestionProvider<class_3915> field_21693 = (commandContext, suggestionsBuilder) -> class_3965.method_17559(
        commandContext.getSource().method_17473().method_20336().method_20477(), suggestionsBuilder
    );

    public static void method_20537(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("bossbar")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17529("add")
                        .then(
                            CommandManager.method_17530("id", class_4181.method_18904())
                                .then(
                                    CommandManager.method_17530("name", class_4009.method_17711())
                                        .executes(
                                            commandContext -> method_20529(
                                                commandContext.getSource(),
                                                class_4181.method_18910(commandContext, "id"),
                                                class_4009.method_17713(commandContext, "name")
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.method_17529("remove")
                        .then(
                            CommandManager.method_17530("id", class_4181.method_18904())
                                .suggests(field_21693)
                                .executes(commandContext -> method_20550(commandContext.getSource(), method_20538(commandContext)))
                        )
                )
                .then(CommandManager.method_17529("list").executes(commandContext -> method_20528(commandContext.getSource())))
                .then(
                    CommandManager.method_17529("set")
                        .then(
                            CommandManager.method_17530("id", class_4181.method_18904())
                                .suggests(field_21693)
                                .then(
                                    CommandManager.method_17529("name")
                                        .then(
                                            CommandManager.method_17530("name", class_4009.method_17711())
                                                .executes(
                                                    commandContext -> method_20534(
                                                        commandContext.getSource(),
                                                        method_20538(commandContext),
                                                        class_4009.method_17713(commandContext, "name")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("color")
                                        .then(
                                            CommandManager.method_17529("pink")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.PINK
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("blue")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.BLUE
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("red")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.RED
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("green")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.GREEN
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("yellow")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.YELLOW
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("purple")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.PURPLE
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("white")
                                                .executes(
                                                    commandContext -> method_20532(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Color.WHITE
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("style")
                                        .then(
                                            CommandManager.method_17529("progress")
                                                .executes(
                                                    commandContext -> method_20533(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Division.PROGRESS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("notched_6")
                                                .executes(
                                                    commandContext -> method_20533(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Division.NOTCHED_6
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("notched_10")
                                                .executes(
                                                    commandContext -> method_20533(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Division.NOTCHED_10
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("notched_12")
                                                .executes(
                                                    commandContext -> method_20533(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Division.NOTCHED_12
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.method_17529("notched_20")
                                                .executes(
                                                    commandContext -> method_20533(
                                                        commandContext.getSource(), method_20538(commandContext), class_2957.Division.NOTCHED_20
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("value")
                                        .then(
                                            CommandManager.method_17530("value", IntegerArgumentType.integer(0))
                                                .executes(
                                                    commandContext -> method_20531(
                                                        commandContext.getSource(),
                                                        method_20538(commandContext),
                                                        IntegerArgumentType.getInteger(commandContext, "value")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("max")
                                        .then(
                                            CommandManager.method_17530("max", IntegerArgumentType.integer(1))
                                                .executes(
                                                    commandContext -> method_20543(
                                                        commandContext.getSource(),
                                                        method_20538(commandContext),
                                                        IntegerArgumentType.getInteger(commandContext, "max")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("visible")
                                        .then(
                                            CommandManager.method_17530("visible", BoolArgumentType.bool())
                                                .executes(
                                                    commandContext -> method_20536(
                                                        commandContext.getSource(),
                                                        method_20538(commandContext),
                                                        BoolArgumentType.getBool(commandContext, "visible")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.method_17529("players")
                                        .executes(
                                            commandContext -> method_20535(commandContext.getSource(), method_20538(commandContext), Collections.emptyList())
                                        )
                                        .then(
                                            CommandManager.method_17530("targets", class_4062.method_17904())
                                                .executes(
                                                    commandContext -> method_20535(
                                                        commandContext.getSource(),
                                                        method_20538(commandContext),
                                                        class_4062.method_17905(commandContext, "targets")
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.method_17529("get")
                        .then(
                            CommandManager.method_17530("id", class_4181.method_18904())
                                .suggests(field_21693)
                                .then(
                                    CommandManager.method_17529("value")
                                        .executes(commandContext -> method_20530(commandContext.getSource(), method_20538(commandContext)))
                                )
                                .then(
                                    CommandManager.method_17529("max")
                                        .executes(commandContext -> method_20542(commandContext.getSource(), method_20538(commandContext)))
                                )
                                .then(
                                    CommandManager.method_17529("visible")
                                        .executes(commandContext -> method_20546(commandContext.getSource(), method_20538(commandContext)))
                                )
                                .then(
                                    CommandManager.method_17529("players")
                                        .executes(commandContext -> method_20548(commandContext.getSource(), method_20538(commandContext)))
                                )
                        )
                )
        );
    }

    private static int method_20530(class_3915 lvt0, class_4402 lvt1) {
        lvt0.method_17459(new TranslatableText("commands.bossbar.get.value", lvt1.method_20475(), lvt1.method_20471()), true);
        return lvt1.method_20471();
    }

    private static int method_20542(class_3915 lvt0, class_4402 lvt1) {
        lvt0.method_17459(new TranslatableText("commands.bossbar.get.max", lvt1.method_20475(), lvt1.method_20473()), true);
        return lvt1.method_20473();
    }

    private static int method_20546(class_3915 lvt0, class_4402 lvt1) {
        if (lvt1.method_21247()) {
            lvt0.method_17459(new TranslatableText("commands.bossbar.get.visible.visible", lvt1.method_20475()), true);
            return 1;
        } else {
            lvt0.method_17459(new TranslatableText("commands.bossbar.get.visible.hidden", lvt1.method_20475()), true);
            return 0;
        }
    }

    private static int method_20548(class_3915 lvt0, class_4402 lvt1) {
        if (lvt1.method_12770().isEmpty()) {
            lvt0.method_17459(new TranslatableText("commands.bossbar.get.players.none", lvt1.method_20475()), true);
        } else {
            lvt0.method_17459(
                new TranslatableText(
                    "commands.bossbar.get.players.some",
                    lvt1.method_20475(),
                    lvt1.method_12770().size(),
                    ChatSerializer.method_20193(lvt1.method_12770(), PlayerEntity::getName)
                ),
                true
            );
        }

        return lvt1.method_12770().size();
    }

    private static int method_20536(class_3915 lvt0, class_4402 lvt1, boolean bl) throws CommandSyntaxException {
        if (lvt1.method_21247() == bl) {
            if (bl) {
                throw field_21703.create();
            } else {
                throw field_21702.create();
            }
        } else {
            lvt1.method_12771(bl);
            if (bl) {
                lvt0.method_17459(new TranslatableText("commands.bossbar.set.visible.success.visible", lvt1.method_20475()), true);
            } else {
                lvt0.method_17459(new TranslatableText("commands.bossbar.set.visible.success.hidden", lvt1.method_20475()), true);
            }

            return 0;
        }
    }

    private static int method_20531(class_3915 lvt0, class_4402 lvt1, int i) throws CommandSyntaxException {
        if (lvt1.method_20471() == i) {
            throw field_21700.create();
        }

        lvt1.method_20465(i);
        lvt0.method_17459(new TranslatableText("commands.bossbar.set.value.success", lvt1.method_20475(), i), true);
        return i;
    }

    private static int method_20543(class_3915 lvt0, class_4402 lvt1, int i) throws CommandSyntaxException {
        if (lvt1.method_20473() == i) {
            throw field_21701.create();
        }

        lvt1.method_20470(i);
        lvt0.method_17459(new TranslatableText("commands.bossbar.set.max.success", lvt1.method_20475(), i), true);
        return i;
    }

    private static int method_20532(class_3915 lvt0, class_4402 lvt1, class_2957.Color color) throws CommandSyntaxException {
        if (lvt1.getColor().equals(color)) {
            throw field_21698.create();
        }

        lvt1.setColor(color);
        lvt0.method_17459(new TranslatableText("commands.bossbar.set.color.success", lvt1.method_20475()), true);
        return 0;
    }

    private static int method_20533(class_3915 lvt0, class_4402 lvt1, class_2957.Division division) throws CommandSyntaxException {
        if (lvt1.getDivision().equals(division)) {
            throw field_21699.create();
        }

        lvt1.setDivision(division);
        lvt0.method_17459(new TranslatableText("commands.bossbar.set.style.success", lvt1.method_20475()), true);
        return 0;
    }

    private static int method_20534(class_3915 lvt0, class_4402 lvt1, Text text) throws CommandSyntaxException {
        Text text2 = ChatSerializer.method_20185(lvt0, text, null);
        if (lvt1.getTitle().equals(text2)) {
            throw field_21697.create();
        }

        lvt1.setTitle(text2);
        lvt0.method_17459(new TranslatableText("commands.bossbar.set.name.success", lvt1.method_20475()), true);
        return 0;
    }

    private static int method_20535(class_3915 lvt0, class_4402 lvt1, Collection<ServerPlayerEntity> collection) throws CommandSyntaxException {
        boolean bl = lvt1.method_20468(collection);
        if (!bl) {
            throw field_21696.create();
        }

        if (lvt1.method_12770().isEmpty()) {
            lvt0.method_17459(new TranslatableText("commands.bossbar.set.players.success.none", lvt1.method_20475()), true);
        } else {
            lvt0.method_17459(
                new TranslatableText(
                    "commands.bossbar.set.players.success.some",
                    lvt1.method_20475(),
                    collection.size(),
                    ChatSerializer.method_20193(collection, PlayerEntity::getName)
                ),
                true
            );
        }

        return lvt1.method_12770().size();
    }

    private static int method_20528(class_3915 lvt0) {
        Collection<class_4402> collection = lvt0.method_17473().method_20336().method_20483();
        if (collection.isEmpty()) {
            lvt0.method_17459(new TranslatableText("commands.bossbar.list.bars.none"), false);
        } else {
            lvt0.method_17459(
                new TranslatableText("commands.bossbar.list.bars.some", collection.size(), ChatSerializer.method_20193(collection, class_4402::method_20475)),
                false
            );
        }

        return collection.size();
    }

    private static int method_20529(class_3915 lvt0, Identifier identifier, Text text) throws CommandSyntaxException {
        class_4403 lvt3 = lvt0.method_17473().method_20336();
        if (lvt3.method_20479(identifier) != null) {
            throw field_21694.create(identifier.toString());
        }

        class_4402 lvt4 = lvt3.method_20480(identifier, ChatSerializer.method_20185(lvt0, text, null));
        lvt0.method_17459(new TranslatableText("commands.bossbar.create.success", lvt4.method_20475()), true);
        return lvt3.method_20483().size();
    }

    private static int method_20550(class_3915 lvt0, class_4402 lvt1) {
        class_4403 lvt2 = lvt0.method_17473().method_20336();
        lvt1.method_21246();
        lvt2.method_20481(lvt1);
        lvt0.method_17459(new TranslatableText("commands.bossbar.remove.success", lvt1.method_20475()), true);
        return lvt2.method_20483().size();
    }

    public static class_4402 method_20538(CommandContext<class_3915> commandContext) throws CommandSyntaxException {
        Identifier identifier = class_4181.method_18910(commandContext, "id");
        class_4402 lvt2 = commandContext.getSource().method_17473().method_20336().method_20479(identifier);
        if (lvt2 == null) {
            throw field_21695.create(identifier.toString());
        } else {
            return lvt2;
        }
    }
}

