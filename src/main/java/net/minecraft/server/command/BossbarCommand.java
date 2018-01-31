package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.TextArgument;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.boss.CustomBossEvent;
import net.minecraft.server.boss.CustomBossEvents;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.BossEvent;

public class BossbarCommand {
    private static final ParameterizedCommandExceptionType CANNOT_CREATE_BOSSBAR_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.bossbar.create.failed", "A bossbar already exists with the id '${id}'", "id"
    );
    private static final ParameterizedCommandExceptionType UNKNOWN_BOSSBAR_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.bossbar.unknown", "No bossbar exists with the id '${id}'", "id"
    );
    private static final SimpleCommandExceptionType PLAYERS_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.players.unchanged", "Nothing changed, those players are already on the bossbar with nobody to add or remove"
    );
    private static final SimpleCommandExceptionType NAME_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.name.unchanged", "Nothing changed, that's already the name of this bossbar"
    );
    private static final SimpleCommandExceptionType COLOR_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.color.unchanged", "Nothing changed, that's already the color of this bossbar"
    );
    private static final SimpleCommandExceptionType STYLE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.style.unchanged", "Nothing changed, that's already the style of this bossbar"
    );
    private static final SimpleCommandExceptionType VALUE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.value.unchanged", "Nothing changed, that's already the value of this bossbar"
    );
    private static final SimpleCommandExceptionType MAX_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.max.unchanged", "Nothing changed, that's already the max of this bossbar"
    );
    private static final SimpleCommandExceptionType VISIBILITY_HIDDEN_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.visibility.unchanged.hidden", "Nothing changed, the bossbar is already hidden"
    );
    private static final SimpleCommandExceptionType VISIBILITY_VISIBLE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        "commands.bossbar.set.visibility.unchanged.visible", "Nothing changed, the bossbar is already visible"
    );
    public static final SuggestionProvider<CommandSourceStack> BOSSBAR_SUGGESTIONS = (commandContext, suggestionsBuilder) -> net.minecraft.command.SuggestionProvider.suggestResource(
        commandContext.getSource().getServer().getCustomBossEvents().getKeys(), suggestionsBuilder
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("bossbar")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("create")
                        .then(
                            CommandManager.argument("id", IdentifierArgument.identifier())
                                .then(
                                    CommandManager.argument("name", TextArgument.text())
                                        .executes(
                                            commandContext -> createBossbar(
                                                commandContext.getSource(),
                                                IdentifierArgument.getId(commandContext, "id"),
                                                TextArgument.getText(commandContext, "name")
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("remove")
                        .then(
                            CommandManager.argument("id", IdentifierArgument.identifier())
                                .suggests(BOSSBAR_SUGGESTIONS)
                                .executes(commandContext -> removeBossbar(commandContext.getSource(), getBossbar(commandContext)))
                        )
                )
                .then(CommandManager.literal("list").executes(commandContext -> listBossbars(commandContext.getSource())))
                .then(
                    CommandManager.literal("set")
                        .then(
                            CommandManager.argument("id", IdentifierArgument.identifier())
                                .suggests(BOSSBAR_SUGGESTIONS)
                                .then(
                                    CommandManager.literal("name")
                                        .then(
                                            CommandManager.argument("name", TextArgument.text())
                                                .executes(
                                                    commandContext -> setName(
                                                        commandContext.getSource(), getBossbar(commandContext), TextArgument.getText(commandContext, "name")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("color")
                                        .then(
                                            CommandManager.literal("pink")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.PINK
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("blue")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.BLUE
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("red")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.RED
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("green")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.GREEN
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("yellow")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.YELLOW
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("purple")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.PURPLE
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("white")
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarColor.WHITE
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("style")
                                        .then(
                                            CommandManager.literal("progress")
                                                .executes(
                                                    commandContext -> setStyle(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarOverlay.PROGRESS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("notched_6")
                                                .executes(
                                                    commandContext -> setStyle(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarOverlay.NOTCHED_6
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("notched_10")
                                                .executes(
                                                    commandContext -> setStyle(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarOverlay.NOTCHED_10
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("notched_12")
                                                .executes(
                                                    commandContext -> setStyle(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarOverlay.NOTCHED_12
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("notched_20")
                                                .executes(
                                                    commandContext -> setStyle(
                                                        commandContext.getSource(), getBossbar(commandContext), BossEvent.BossBarOverlay.NOTCHED_20
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("value")
                                        .then(
                                            CommandManager.argument("value", IntegerArgumentType.integer(0))
                                                .executes(
                                                    commandContext -> setValue(
                                                        commandContext.getSource(),
                                                        getBossbar(commandContext),
                                                        IntegerArgumentType.getInteger(commandContext, "value")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("max")
                                        .then(
                                            CommandManager.argument("max", IntegerArgumentType.integer(1))
                                                .executes(
                                                    commandContext -> setMax(
                                                        commandContext.getSource(),
                                                        getBossbar(commandContext),
                                                        IntegerArgumentType.getInteger(commandContext, "max")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("visible")
                                        .then(
                                            CommandManager.argument("visible", BoolArgumentType.bool())
                                                .executes(
                                                    commandContext -> setVisible(
                                                        commandContext.getSource(),
                                                        getBossbar(commandContext),
                                                        BoolArgumentType.getBool(commandContext, "visible")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("players")
                                        .executes(commandContext -> setPlayers(commandContext.getSource(), getBossbar(commandContext), Collections.emptyList()))
                                        .then(
                                            CommandManager.argument("targets", EntityArgument.players())
                                                .executes(
                                                    commandContext -> setPlayers(
                                                        commandContext.getSource(),
                                                        getBossbar(commandContext),
                                                        EntityArgument.getOptionalPlayers(commandContext, "targets")
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("get")
                        .then(
                            CommandManager.argument("id", IdentifierArgument.identifier())
                                .suggests(BOSSBAR_SUGGESTIONS)
                                .then(
                                    CommandManager.literal("value")
                                        .executes(commandContext -> getValue(commandContext.getSource(), getBossbar(commandContext)))
                                )
                                .then(CommandManager.literal("max").executes(commandContext -> getMax(commandContext.getSource(), getBossbar(commandContext))))
                                .then(
                                    CommandManager.literal("visible")
                                        .executes(commandContext -> getVisible(commandContext.getSource(), getBossbar(commandContext)))
                                )
                                .then(
                                    CommandManager.literal("players")
                                        .executes(commandContext -> getPlayers(commandContext.getSource(), getBossbar(commandContext)))
                                )
                        )
                )
        );
    }

    private static int getValue(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent) {
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.get.value", customBossEvent.getDisplayName(), customBossEvent.getValue()), true);
        return customBossEvent.getValue();
    }

    private static int getMax(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent) {
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.get.max", customBossEvent.getDisplayName(), customBossEvent.getMaxValue()), true);
        return customBossEvent.getMaxValue();
    }

    private static int getVisible(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent) {
        if (customBossEvent.isVisible()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.get.visible.visible", customBossEvent.getDisplayName()), true);
            return 1;
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.get.visible.hidden", customBossEvent.getDisplayName()), true);
            return 0;
        }
    }

    private static int getPlayers(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent) {
        if (customBossEvent.getPlayers().isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.get.players.none", customBossEvent.getDisplayName()), true);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.bossbar.get.players.some",
                    customBossEvent.getDisplayName(),
                    customBossEvent.getPlayers().size(),
                    TextUtils.join(customBossEvent.getPlayers(), PlayerEntity::getDisplayName)
                ),
                true
            );
        }

        return customBossEvent.getPlayers().size();
    }

    private static int setVisible(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, boolean bl) throws CommandSyntaxException {
        if (customBossEvent.isVisible() == bl) {
            if (bl) {
                throw VISIBILITY_VISIBLE_UNCHANGED_EXCEPTION.create();
            } else {
                throw VISIBILITY_HIDDEN_UNCHANGED_EXCEPTION.create();
            }
        } else {
            customBossEvent.setVisible(bl);
            if (bl) {
                commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.visible.success.visible", customBossEvent.getDisplayName()), true);
            } else {
                commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.visible.success.hidden", customBossEvent.getDisplayName()), true);
            }

            return 0;
        }
    }

    private static int setValue(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, int i) throws CommandSyntaxException {
        if (customBossEvent.getValue() == i) {
            throw VALUE_UNCHANGED_EXCEPTION.create();
        }

        customBossEvent.setValue(i);
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.value.success", customBossEvent.getDisplayName(), i), true);
        return i;
    }

    private static int setMax(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, int i) throws CommandSyntaxException {
        if (customBossEvent.getMaxValue() == i) {
            throw MAX_UNCHANGED_EXCEPTION.create();
        }

        customBossEvent.setMaxValue(i);
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.max.success", customBossEvent.getDisplayName(), i), true);
        return i;
    }

    private static int setColor(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, BossEvent.BossBarColor bossBarColor) throws CommandSyntaxException {
        if (customBossEvent.getColor().equals(bossBarColor)) {
            throw COLOR_UNCHANGED_EXCEPTION.create();
        }

        customBossEvent.setColor(bossBarColor);
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.color.success", customBossEvent.getDisplayName()), true);
        return 0;
    }

    private static int setStyle(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, BossEvent.BossBarOverlay bossBarOverlay) throws CommandSyntaxException {
        if (customBossEvent.getOverlay().equals(bossBarOverlay)) {
            throw STYLE_UNCHANGED_EXCEPTION.create();
        }

        customBossEvent.setOverlay(bossBarOverlay);
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.style.success", customBossEvent.getDisplayName()), true);
        return 0;
    }

    private static int setName(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, Text text) throws CommandSyntaxException {
        Text text2 = TextUtils.updateForEntity(commandSourceStack, text, null);
        if (customBossEvent.getName().equals(text2)) {
            throw NAME_UNCHANGED_EXCEPTION.create();
        }

        customBossEvent.setName(text2);
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.name.success", customBossEvent.getDisplayName()), true);
        return 0;
    }

    private static int setPlayers(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent, Collection<ServerPlayerEntity> collection) throws CommandSyntaxException {
        boolean bl = customBossEvent.setPlayers(collection);
        if (!bl) {
            throw PLAYERS_UNCHANGED_EXCEPTION.create();
        }

        if (customBossEvent.getPlayers().isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.set.players.success.none", customBossEvent.getDisplayName()), true);
        } else if (customBossEvent.getPlayers().isEmpty()) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.bossbar.set.players.success.some",
                    customBossEvent.getDisplayName(),
                    collection.size(),
                    TextUtils.join(collection, PlayerEntity::getDisplayName)
                ),
                true
            );
        }

        return customBossEvent.getPlayers().size();
    }

    private static int listBossbars(CommandSourceStack commandSourceStack) {
        Collection<CustomBossEvent> collection = commandSourceStack.getServer().getCustomBossEvents().getEvents();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.list.bars.none"), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.bossbar.list.bars.some", collection.size(), TextUtils.join(collection, CustomBossEvent::getDisplayName)), false
            );
        }

        return collection.size();
    }

    private static int createBossbar(CommandSourceStack commandSourceStack, Identifier identifier, Text text) throws CommandSyntaxException {
        CustomBossEvents customBossEvents = commandSourceStack.getServer().getCustomBossEvents();
        if (customBossEvents.get(identifier) != null) {
            throw CANNOT_CREATE_BOSSBAR_EXCEPTION.create(identifier.toString());
        }

        CustomBossEvent customBossEvent = customBossEvents.create(identifier, TextUtils.updateForEntity(commandSourceStack, text, null));
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.create.success", customBossEvent.getDisplayName()), true);
        return customBossEvents.getEvents().size();
    }

    private static int removeBossbar(CommandSourceStack commandSourceStack, CustomBossEvent customBossEvent) {
        CustomBossEvents customBossEvents = commandSourceStack.getServer().getCustomBossEvents();
        customBossEvent.clearPlayers();
        customBossEvents.remove(customBossEvent);
        commandSourceStack.sendSuccess(new TranslatableText("commands.bossbar.remove.success", customBossEvent.getDisplayName()), true);
        return customBossEvents.getEvents().size();
    }

    public static CustomBossEvent getBossbar(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
        Identifier identifier = IdentifierArgument.getId(commandContext, "id");
        CustomBossEvent customBossEvent = commandContext.getSource().getServer().getCustomBossEvents().get(identifier);
        if (customBossEvent == null) {
            throw UNKNOWN_BOSSBAR_EXCEPTION.create(identifier.toString());
        } else {
            return customBossEvent;
        }
    }
}

