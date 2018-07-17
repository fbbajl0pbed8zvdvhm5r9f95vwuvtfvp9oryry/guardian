package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.command.argument.ColorArgument;
import net.minecraft.command.argument.ScoreHolderArgument;
import net.minecraft.command.argument.TeamArgument;
import net.minecraft.command.argument.TextArgument;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class TeamCommand {
    private static final SimpleCommandExceptionType TEAM_ALREADY_EXISTS_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.add.duplicate")
    );
    private static final DynamicCommandExceptionType TEAM_NAME_TOO_LONG_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.team.add.longName", object)
    );
    private static final SimpleCommandExceptionType TEAM_ALREADY_EMPTY_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.empty.unchanged")
    );
    private static final SimpleCommandExceptionType TEAM_NAME_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.name.unchanged")
    );
    private static final SimpleCommandExceptionType TEAM_COLOR_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.color.unchanged")
    );
    private static final SimpleCommandExceptionType FRIENDLY_FIRE_ALREADY_ENABLED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.friendlyfire.alreadyEnabled")
    );
    private static final SimpleCommandExceptionType FRIENDLY_FIRE_ALREADY_DISABLED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.friendlyfire.alreadyDisabled")
    );
    private static final SimpleCommandExceptionType SHOW_FRIENDLY_INVISIBLES_ALREADY_ENABLED = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.seeFriendlyInvisibles.alreadyEnabled")
    );
    private static final SimpleCommandExceptionType SHOW_FRIENDLY_INVISIBLES_ALREADY_DISABLED = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.seeFriendlyInvisibles.alreadyDisabled")
    );
    private static final SimpleCommandExceptionType NAME_TAG_VISIBILITY_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.nametagVisibility.unchanged")
    );
    private static final SimpleCommandExceptionType DEATH_MESSAGE_VISIBILITY_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.deathMessageVisibility.unchanged")
    );
    private static final SimpleCommandExceptionType COLLISION_RULE_UNCHANGED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.team.option.collisionRule.unchanged")
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("team")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("list")
                        .executes(commandContext -> listTeams(commandContext.getSource()))
                        .then(
                            CommandManager.argument("team", TeamArgument.team())
                                .executes(commandContext -> listMembers(commandContext.getSource(), TeamArgument.getTeam(commandContext, "team")))
                        )
                )
                .then(
                    CommandManager.literal("add")
                        .then(
                            CommandManager.argument("team", StringArgumentType.word())
                                .executes(commandContext -> addTeam(commandContext.getSource(), StringArgumentType.getString(commandContext, "team")))
                                .then(
                                    CommandManager.argument("displayName", TextArgument.text())
                                        .executes(
                                            commandContext -> addTeam(
                                                commandContext.getSource(),
                                                StringArgumentType.getString(commandContext, "team"),
                                                TextArgument.getText(commandContext, "displayName")
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("remove")
                        .then(
                            CommandManager.argument("team", TeamArgument.team())
                                .executes(commandContext -> removeTeam(commandContext.getSource(), TeamArgument.getTeam(commandContext, "team")))
                        )
                )
                .then(
                    CommandManager.literal("empty")
                        .then(
                            CommandManager.argument("team", TeamArgument.team())
                                .executes(commandContext -> clearTeam(commandContext.getSource(), TeamArgument.getTeam(commandContext, "team")))
                        )
                )
                .then(
                    CommandManager.literal("join")
                        .then(
                            CommandManager.argument("team", TeamArgument.team())
                                .executes(
                                    commandContext -> joinTeam(
                                        commandContext.getSource(),
                                        TeamArgument.getTeam(commandContext, "team"),
                                        Collections.singleton(commandContext.getSource().getEntityOrThrow().getScoreboardName())
                                    )
                                )
                                .then(
                                    CommandManager.argument("members", ScoreHolderArgument.scoreHolders())
                                        .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                        .executes(
                                            commandContext -> joinTeam(
                                                commandContext.getSource(),
                                                TeamArgument.getTeam(commandContext, "team"),
                                                ScoreHolderArgument.getNamesOrDefault(commandContext, "members")
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("leave")
                        .then(
                            CommandManager.argument("members", ScoreHolderArgument.scoreHolders())
                                .suggests(ScoreHolderArgument.SCORE_HOLDER_SUGGESTIONS)
                                .executes(
                                    commandContext -> leaveTeam(commandContext.getSource(), ScoreHolderArgument.getNamesOrDefault(commandContext, "members"))
                                )
                        )
                )
                .then(
                    CommandManager.literal("modify")
                        .then(
                            CommandManager.argument("team", TeamArgument.team())
                                .then(
                                    CommandManager.literal("displayName")
                                        .then(
                                            CommandManager.argument("displayName", TextArgument.text())
                                                .executes(
                                                    commandContext -> setDisplayName(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        TextArgument.getText(commandContext, "displayName")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("color")
                                        .then(
                                            CommandManager.argument("value", ColorArgument.color())
                                                .executes(
                                                    commandContext -> setColor(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        ColorArgument.getColor(commandContext, "value")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("friendlyFire")
                                        .then(
                                            CommandManager.argument("allowed", BoolArgumentType.bool())
                                                .executes(
                                                    commandContext -> setAllowFriendlyFire(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        BoolArgumentType.getBool(commandContext, "allowed")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("seeFriendlyInvisibles")
                                        .then(
                                            CommandManager.argument("allowed", BoolArgumentType.bool())
                                                .executes(
                                                    commandContext -> setShowFriendlyInvisibles(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        BoolArgumentType.getBool(commandContext, "allowed")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("nametagVisibility")
                                        .then(
                                            CommandManager.literal("never")
                                                .executes(
                                                    commandContext -> setNameTagVisibility(
                                                        commandContext.getSource(), TeamArgument.getTeam(commandContext, "team"), AbstractTeam.Visibility.NEVER
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("hideForOtherTeams")
                                                .executes(
                                                    commandContext -> setNameTagVisibility(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.Visibility.HIDE_FOR_OTHER_TEAMS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("hideForOwnTeam")
                                                .executes(
                                                    commandContext -> setNameTagVisibility(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.Visibility.HIDE_FOR_OWN_TEAM
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("always")
                                                .executes(
                                                    commandContext -> setNameTagVisibility(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.Visibility.ALWAYS
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("deathMessageVisibility")
                                        .then(
                                            CommandManager.literal("never")
                                                .executes(
                                                    commandContext -> setDeathMessageVisibility(
                                                        commandContext.getSource(), TeamArgument.getTeam(commandContext, "team"), AbstractTeam.Visibility.NEVER
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("hideForOtherTeams")
                                                .executes(
                                                    commandContext -> setDeathMessageVisibility(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.Visibility.HIDE_FOR_OTHER_TEAMS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("hideForOwnTeam")
                                                .executes(
                                                    commandContext -> setDeathMessageVisibility(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.Visibility.HIDE_FOR_OWN_TEAM
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("always")
                                                .executes(
                                                    commandContext -> setDeathMessageVisibility(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.Visibility.ALWAYS
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("collisionRule")
                                        .then(
                                            CommandManager.literal("never")
                                                .executes(
                                                    commandContext -> setCollisionRule(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.CollisionRule.NEVER
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("pushOwnTeam")
                                                .executes(
                                                    commandContext -> setCollisionRule(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.CollisionRule.HIDE_FOR_OWN_TEAM
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("pushOtherTeams")
                                                .executes(
                                                    commandContext -> setCollisionRule(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.CollisionRule.HIDE_FOR_OTHER_TEAMS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("always")
                                                .executes(
                                                    commandContext -> setCollisionRule(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        AbstractTeam.CollisionRule.ALWAYS
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("prefix")
                                        .then(
                                            CommandManager.argument("prefix", TextArgument.text())
                                                .executes(
                                                    commandContext -> setPrefix(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        TextArgument.getText(commandContext, "prefix")
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("suffix")
                                        .then(
                                            CommandManager.argument("suffix", TextArgument.text())
                                                .executes(
                                                    commandContext -> setSuffix(
                                                        commandContext.getSource(),
                                                        TeamArgument.getTeam(commandContext, "team"),
                                                        TextArgument.getText(commandContext, "suffix")
                                                    )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int leaveTeam(CommandSourceStack commandSourceStack, Collection<String> collection) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();

        for (String string : collection) {
            scoreboard.removeMemberFromTeam(string);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.team.leave.success.single", collection.iterator().next()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.team.leave.success.multiple", collection.size()), true);
        }

        return collection.size();
    }

    private static int joinTeam(CommandSourceStack commandSourceStack, Team team, Collection<String> collection) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();

        for (String string : collection) {
            scoreboard.addMemberToTeam(string, team);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.team.join.success.single", collection.iterator().next(), team.getDecoratedDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.team.join.success.multiple", collection.size(), team.getDecoratedDisplayName()), true);
        }

        return collection.size();
    }

    private static int setNameTagVisibility(CommandSourceStack commandSourceStack, Team team, AbstractTeam.Visibility visibility) throws CommandSyntaxException {
        if (team.getNameTagVisibility() == visibility) {
            throw NAME_TAG_VISIBILITY_UNCHANGED_EXCEPTION.create();
        }

        team.setNameTagVisibility(visibility);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.team.option.nametagVisibility.success", team.getDecoratedDisplayName(), visibility.getDisplayName()), true
        );
        return 0;
    }

    private static int setDeathMessageVisibility(CommandSourceStack commandSourceStack, Team team, AbstractTeam.Visibility visibility) throws CommandSyntaxException {
        if (team.getDeathMessageVisibility() == visibility) {
            throw DEATH_MESSAGE_VISIBILITY_UNCHANGED_EXCEPTION.create();
        }

        team.setDeathMessageVisibility(visibility);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.team.option.deathMessageVisibility.success", team.getDecoratedDisplayName(), visibility.getDisplayName()), true
        );
        return 0;
    }

    private static int setCollisionRule(CommandSourceStack commandSourceStack, Team team, AbstractTeam.CollisionRule collisionRule) throws CommandSyntaxException {
        if (team.getCollisionRule() == collisionRule) {
            throw COLLISION_RULE_UNCHANGED_EXCEPTION.create();
        }

        team.setCollisionRule(collisionRule);
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.team.option.collisionRule.success", team.getDecoratedDisplayName(), collisionRule.getDisplayName()), true
        );
        return 0;
    }

    private static int setShowFriendlyInvisibles(CommandSourceStack commandSourceStack, Team team, boolean bl) throws CommandSyntaxException {
        if (team.showFriendlyInvisibles() == bl) {
            if (bl) {
                throw SHOW_FRIENDLY_INVISIBLES_ALREADY_ENABLED.create();
            } else {
                throw SHOW_FRIENDLY_INVISIBLES_ALREADY_DISABLED.create();
            }
        } else {
            team.setAllowFriendlyFire(bl);
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.team.option.seeFriendlyInvisibles." + (bl ? "enabled" : "disabled"), team.getDecoratedDisplayName()), true
            );
            return 0;
        }
    }

    private static int setAllowFriendlyFire(CommandSourceStack commandSourceStack, Team team, boolean bl) throws CommandSyntaxException {
        if (team.allowFriendlyFire() == bl) {
            if (bl) {
                throw FRIENDLY_FIRE_ALREADY_ENABLED_EXCEPTION.create();
            } else {
                throw FRIENDLY_FIRE_ALREADY_DISABLED_EXCEPTION.create();
            }
        } else {
            team.setShowFriendlyInvisibles(bl);
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.team.option.friendlyfire." + (bl ? "enabled" : "disabled"), team.getDecoratedDisplayName()), true
            );
            return 0;
        }
    }

    private static int setDisplayName(CommandSourceStack commandSourceStack, Team team, Text text) throws CommandSyntaxException {
        if (team.getDisplayName().equals(text)) {
            throw TEAM_NAME_UNCHANGED_EXCEPTION.create();
        }

        team.setDisplayName(text);
        commandSourceStack.sendSuccess(new TranslatableText("commands.team.option.name.success", team.getDecoratedDisplayName()), true);
        return 0;
    }

    private static int setColor(CommandSourceStack commandSourceStack, Team team, Formatting formatting) throws CommandSyntaxException {
        if (team.getColor() == formatting) {
            throw TEAM_COLOR_UNCHANGED_EXCEPTION.create();
        }

        team.setColor(formatting);
        commandSourceStack.sendSuccess(new TranslatableText("commands.team.option.color.success", team.getDecoratedDisplayName(), formatting.getName()), true);
        return 0;
    }

    private static int clearTeam(CommandSourceStack commandSourceStack, Team team) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        Collection<String> collection = Lists.newArrayList(team.getMembers());
        if (collection.isEmpty()) {
            throw TEAM_ALREADY_EMPTY_EXCEPTION.create();
        }

        for (String string : collection) {
            scoreboard.removeMemberFromTeam(string, team);
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.team.empty.success", collection.size(), team.getDecoratedDisplayName()), true);
        return collection.size();
    }

    private static int removeTeam(CommandSourceStack commandSourceStack, Team team) {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        scoreboard.removeTeam(team);
        commandSourceStack.sendSuccess(new TranslatableText("commands.team.remove.success", team.getDecoratedDisplayName()), true);
        return scoreboard.getTeams().size();
    }

    private static int addTeam(CommandSourceStack commandSourceStack, String string) throws CommandSyntaxException {
        return addTeam(commandSourceStack, string, new LiteralText(string));
    }

    private static int addTeam(CommandSourceStack commandSourceStack, String string, Text text) throws CommandSyntaxException {
        Scoreboard scoreboard = commandSourceStack.getServer().getScoreboard();
        if (scoreboard.getTeam(string) != null) {
            throw TEAM_ALREADY_EXISTS_EXCEPTION.create();
        }

        if (string.length() > 16) {
            throw TEAM_NAME_TOO_LONG_EXCEPTION.create(16);
        }

        Team team = scoreboard.addTeam(string);
        team.setDisplayName(text);
        commandSourceStack.sendSuccess(new TranslatableText("commands.team.add.success", team.getDecoratedDisplayName()), true);
        return scoreboard.getTeams().size();
    }

    private static int listMembers(CommandSourceStack commandSourceStack, Team team) {
        Collection<String> collection = team.getMembers();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.team.list.members.empty", team.getDecoratedDisplayName()), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.team.list.members.success", team.getDecoratedDisplayName(), collection.size(), TextUtils.formatList(collection)),
                false
            );
        }

        return collection.size();
    }

    private static int listTeams(CommandSourceStack commandSourceStack) {
        Collection<Team> collection = commandSourceStack.getServer().getScoreboard().getTeams();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.team.list.teams.empty"), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.team.list.teams.success", collection.size(), TextUtils.join(collection, Team::getDecoratedDisplayName)), false
            );
        }

        return collection.size();
    }

    private static int setPrefix(CommandSourceStack commandSourceStack, Team team, Text text) {
        team.setPrefix(text);
        commandSourceStack.sendSuccess(new TranslatableText("commands.team.option.prefix.success", text), false);
        return 1;
    }

    private static int setSuffix(CommandSourceStack commandSourceStack, Team team, Text text) {
        team.setSuffix(text);
        commandSourceStack.sendSuccess(new TranslatableText("commands.team.option.suffix.success", text), false);
        return 1;
    }
}

