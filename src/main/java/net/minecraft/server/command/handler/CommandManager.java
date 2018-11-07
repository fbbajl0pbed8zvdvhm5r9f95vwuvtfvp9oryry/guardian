package net.minecraft.server.command.handler;

import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.SuggestionProviders;
import net.minecraft.command.serdes.ArgumentSerializers;
import net.minecraft.network.packet.s2c.play.CommandsS2CPacket;
import net.minecraft.server.command.AdvancementCommand;
import net.minecraft.server.command.BossbarCommand;
import net.minecraft.server.command.ClearCommand;
import net.minecraft.server.command.CloneCommand;
import net.minecraft.server.command.DataCommand;
import net.minecraft.server.command.DatapackCommand;
import net.minecraft.server.command.DebugCommand;
import net.minecraft.server.command.DefaultGameModeCommand;
import net.minecraft.server.command.DifficultyCommand;
import net.minecraft.server.command.EffectCommand;
import net.minecraft.server.command.EnchantCommand;
import net.minecraft.server.command.ExecuteCommand;
import net.minecraft.server.command.ExperienceCommand;
import net.minecraft.server.command.FillCommand;
import net.minecraft.server.command.ForceLoadCommand;
import net.minecraft.server.command.FunctionCommand;
import net.minecraft.server.command.GameModeCommand;
import net.minecraft.server.command.GameRuleCommand;
import net.minecraft.server.command.GiveCommand;
import net.minecraft.server.command.HelpCommand;
import net.minecraft.server.command.KillCommand;
import net.minecraft.server.command.LocateCommand;
import net.minecraft.server.command.MeCommand;
import net.minecraft.server.command.ParticleCommand;
import net.minecraft.server.command.PlaySoundCommand;
import net.minecraft.server.command.RecipeCommand;
import net.minecraft.server.command.ReloadCommand;
import net.minecraft.server.command.ReplaceItemCommand;
import net.minecraft.server.command.SayCommand;
import net.minecraft.server.command.ScoreboardCommand;
import net.minecraft.server.command.SeedCommand;
import net.minecraft.server.command.SetBlockCommand;
import net.minecraft.server.command.SetWorldSpawnCommand;
import net.minecraft.server.command.SpawnPointCommand;
import net.minecraft.server.command.SpreadPlayersCommand;
import net.minecraft.server.command.StopSoundCommand;
import net.minecraft.server.command.SummonCommand;
import net.minecraft.server.command.TagCommand;
import net.minecraft.server.command.TeamCommand;
import net.minecraft.server.command.TeleportCommand;
import net.minecraft.server.command.TellCommand;
import net.minecraft.server.command.TellRawCommand;
import net.minecraft.server.command.TimeCommand;
import net.minecraft.server.command.TitleCommand;
import net.minecraft.server.command.TriggerCommand;
import net.minecraft.server.command.WeatherCommand;
import net.minecraft.server.command.WorldBorderCommand;
import net.minecraft.server.command.exception.CommandRuntimeException;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.dedicated.command.BanCommand;
import net.minecraft.server.dedicated.command.BanIpCommand;
import net.minecraft.server.dedicated.command.BanListCommand;
import net.minecraft.server.dedicated.command.DeOpCommand;
import net.minecraft.server.dedicated.command.KickCommand;
import net.minecraft.server.dedicated.command.ListCommand;
import net.minecraft.server.dedicated.command.OpCommand;
import net.minecraft.server.dedicated.command.PardonCommand;
import net.minecraft.server.dedicated.command.PardonIpCommand;
import net.minecraft.server.dedicated.command.SaveAllCommand;
import net.minecraft.server.dedicated.command.SaveOffCommand;
import net.minecraft.server.dedicated.command.SaveOnCommand;
import net.minecraft.server.dedicated.command.SetIdleTimeoutCommand;
import net.minecraft.server.dedicated.command.StopCommand;
import net.minecraft.server.dedicated.command.WhitelistCommand;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.integrated.command.PublishCommand;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_41824216;
import net.minecraft.unmapped.C_95746321;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

    public CommandManager(boolean bl) {
        AdvancementCommand.register(this.dispatcher);
        ExecuteCommand.register(this.dispatcher);
        BossbarCommand.register(this.dispatcher);
        ClearCommand.register(this.dispatcher);
        CloneCommand.register(this.dispatcher);
        DataCommand.register(this.dispatcher);
        DatapackCommand.register(this.dispatcher);
        DebugCommand.register(this.dispatcher);
        DefaultGameModeCommand.register(this.dispatcher);
        DifficultyCommand.register(this.dispatcher);
        EffectCommand.register(this.dispatcher);
        MeCommand.register(this.dispatcher);
        EnchantCommand.register(this.dispatcher);
        ExperienceCommand.register(this.dispatcher);
        FillCommand.register(this.dispatcher);
        ForceLoadCommand.register(this.dispatcher);
        FunctionCommand.register(this.dispatcher);
        GameModeCommand.register(this.dispatcher);
        GameRuleCommand.register(this.dispatcher);
        GiveCommand.register(this.dispatcher);
        HelpCommand.register(this.dispatcher);
        KickCommand.register(this.dispatcher);
        KillCommand.register(this.dispatcher);
        ListCommand.register(this.dispatcher);
        LocateCommand.register(this.dispatcher);
        C_95746321.m_00629845(this.dispatcher);
        TellCommand.register(this.dispatcher);
        ParticleCommand.register(this.dispatcher);
        PlaySoundCommand.register(this.dispatcher);
        PublishCommand.register(this.dispatcher);
        ReloadCommand.register(this.dispatcher);
        RecipeCommand.register(this.dispatcher);
        ReplaceItemCommand.register(this.dispatcher);
        SayCommand.register(this.dispatcher);
        C_41824216.m_44183402(this.dispatcher);
        ScoreboardCommand.register(this.dispatcher);
        SeedCommand.register(this.dispatcher);
        SetBlockCommand.register(this.dispatcher);
        SpawnPointCommand.register(this.dispatcher);
        SetWorldSpawnCommand.register(this.dispatcher);
        SpreadPlayersCommand.register(this.dispatcher);
        StopSoundCommand.register(this.dispatcher);
        SummonCommand.register(this.dispatcher);
        TagCommand.register(this.dispatcher);
        TeamCommand.register(this.dispatcher);
        TeleportCommand.register(this.dispatcher);
        TellRawCommand.register(this.dispatcher);
        TimeCommand.register(this.dispatcher);
        TitleCommand.register(this.dispatcher);
        TriggerCommand.register(this.dispatcher);
        WeatherCommand.register(this.dispatcher);
        WorldBorderCommand.register(this.dispatcher);
        if (bl) {
            BanIpCommand.register(this.dispatcher);
            BanListCommand.register(this.dispatcher);
            BanCommand.register(this.dispatcher);
            DeOpCommand.register(this.dispatcher);
            OpCommand.register(this.dispatcher);
            PardonCommand.register(this.dispatcher);
            PardonIpCommand.register(this.dispatcher);
            SaveAllCommand.register(this.dispatcher);
            SaveOffCommand.register(this.dispatcher);
            SaveOnCommand.register(this.dispatcher);
            SetIdleTimeoutCommand.register(this.dispatcher);
            StopCommand.register(this.dispatcher);
            WhitelistCommand.register(this.dispatcher);
        }

        this.dispatcher
            .findAmbiguities(
                (commandNode, commandNode2, commandNode3, collection) -> LOGGER.warn(
                    "Ambiguity between arguments {} and {} with inputs: {}",
                    this.dispatcher.getPath(commandNode2),
                    this.dispatcher.getPath(commandNode3),
                    collection
                )
            );
        this.dispatcher.setConsumer((commandContext, blx, i) -> commandContext.getSource().onCommandComplete(commandContext, blx, i));
    }

    public void writeCommands(File file) {
        try {
            Files.write(
                new GsonBuilder().setPrettyPrinting().create().toJson(ArgumentSerializers.serializeNodeToJson(this.dispatcher, this.dispatcher.getRoot())),
                file,
                StandardCharsets.UTF_8
            );
        } catch (IOException iOException) {
            LOGGER.error("Couldn't write out command tree!", iOException);
        }
    }

    public int run(CommandSourceStack commandSourceStack, String string) {
        StringReader stringReader = new StringReader(string);
        if (stringReader.canRead() && stringReader.peek() == '/') {
            stringReader.skip();
        }

        commandSourceStack.getServer().m_87981447().push(string);

        try {
            return this.dispatcher.execute(stringReader, commandSourceStack);
        } catch (CommandRuntimeException commandRuntimeException) {
            commandSourceStack.sendFailure(commandRuntimeException.getMessage());
            return 0;
        } catch (CommandSyntaxException commandSyntaxException) {
            commandSourceStack.sendFailure(TextUtils.fromMessage(commandSyntaxException.getRawMessage()));
            if (commandSyntaxException.getInput() != null && commandSyntaxException.getCursor() >= 0) {
                int i = Math.min(commandSyntaxException.getInput().length(), commandSyntaxException.getCursor());
                Text text = new LiteralText("")
                    .setFormatting(Formatting.GRAY)
                    .withStyle(style -> style.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, string)));
                if (i > 10) {
                    text.append("...");
                }

                text.append(commandSyntaxException.getInput().substring(Math.max(0, i - 10), i));
                if (i < commandSyntaxException.getInput().length()) {
                    Text text2 = new LiteralText(commandSyntaxException.getInput().substring(i)).setFormatting(Formatting.RED, Formatting.UNDERLINE);
                    text.append(text2);
                }

                text.append(new TranslatableText("command.context.here").setFormatting(Formatting.RED, Formatting.ITALIC));
                commandSourceStack.sendFailure(text);
            }

            return 0;
        } catch (Exception exception) {
            Text text3 = new LiteralText(exception.getMessage() == null ? exception.getClass().getName() : exception.getMessage());
            if (LOGGER.isDebugEnabled()) {
                StackTraceElement[] stackTraceElements = exception.getStackTrace();

                for (int j = 0; j < Math.min(stackTraceElements.length, 3); j++) {
                    text3.append("\n\n")
                        .append(stackTraceElements[j].getMethodName())
                        .append("\n ")
                        .append(stackTraceElements[j].getFileName())
                        .append(":")
                        .append(String.valueOf(stackTraceElements[j].getLineNumber()));
                }
            }

            commandSourceStack.sendFailure(
                new TranslatableText("command.failed").withStyle(style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, text3)))
            );
            return 0;
        } finally {
            commandSourceStack.getServer().m_87981447().pop();
        }
    }

    public void sendCommands(ServerPlayerEntity serverPlayerEntity) {
        Map<CommandNode<CommandSourceStack>, CommandNode<SuggestionProvider>> map = Maps.newHashMap();
        RootCommandNode<SuggestionProvider> rootCommandNode = new RootCommandNode<>();
        map.put(this.dispatcher.getRoot(), rootCommandNode);
        this.findAvailableCommands(this.dispatcher.getRoot(), rootCommandNode, serverPlayerEntity.createCommandSourceStack(), map);
        serverPlayerEntity.networkHandler.sendPacket(new CommandsS2CPacket(rootCommandNode));
    }

    private void findAvailableCommands(
        CommandNode<CommandSourceStack> commandNode,
        CommandNode<SuggestionProvider> commandNode2,
        CommandSourceStack commandSourceStack,
        Map<CommandNode<CommandSourceStack>, CommandNode<SuggestionProvider>> map
    ) {
        for (CommandNode<CommandSourceStack> commandNode3 : commandNode.getChildren()) {
            if (commandNode3.canUse(commandSourceStack)) {
                ArgumentBuilder<SuggestionProvider, ?> argumentBuilder = commandNode3.createBuilder();
                argumentBuilder.requires(suggestionProvider -> true);
                if (argumentBuilder.getCommand() != null) {
                    argumentBuilder.executes(commandContext -> 0);
                }

                if (argumentBuilder instanceof RequiredArgumentBuilder) {
                    RequiredArgumentBuilder<SuggestionProvider, ?> requiredArgumentBuilder = (RequiredArgumentBuilder<SuggestionProvider, ?>)argumentBuilder;
                    if (requiredArgumentBuilder.getSuggestionsProvider() != null) {
                        requiredArgumentBuilder.suggests(SuggestionProviders.orDefault(requiredArgumentBuilder.getSuggestionsProvider()));
                    }
                }

                if (argumentBuilder.getRedirect() != null) {
                    argumentBuilder.redirect(map.get(argumentBuilder.getRedirect()));
                }

                CommandNode<SuggestionProvider> commandNode4 = argumentBuilder.build();
                map.put(commandNode3, commandNode4);
                commandNode2.addChild(commandNode4);
                if (!commandNode3.getChildren().isEmpty()) {
                    this.findAvailableCommands(commandNode3, commandNode4, commandSourceStack, map);
                }
            }
        }
    }

    public static LiteralArgumentBuilder<CommandSourceStack> literal(String string) {
        return LiteralArgumentBuilder.literal(string);
    }

    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String string, ArgumentType<T> argumentType) {
        return RequiredArgumentBuilder.argument(string, argumentType);
    }

    public static Predicate<String> validator(CommandManager.Parser parser) {
        return string -> {
            try {
                parser.parse(new StringReader(string));
                return true;
            } catch (CommandSyntaxException commandSyntaxException) {
                return false;
            }
        };
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return this.dispatcher;
    }

    @FunctionalInterface
    public interface Parser {
        void parse(StringReader stringReader) throws CommandSyntaxException;
    }
}

