package net.minecraft.server.command.handler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.Command;
import net.minecraft.server.command.TargetSelector;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class CommandRegistry implements CommandHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, Command> commandsByName = Maps.newHashMap();
    private final Set<Command> commands = Sets.newHashSet();

    @Override
    public int run(CommandSource commandSource, String string) {
        string = string.trim();
        if (string.startsWith("/")) {
            string = string.substring(1);
        }

        String[] strings = string.split(" ");
        String string2 = strings[0];
        strings = getCommandArgs(strings);
        Command command = this.commandsByName.get(string2);
        int i = 0;

        try {
            int j = this.getIndexOfTargetSelector(command, strings);
            if (command == null) {
                TranslatableText translatableText = new TranslatableText("commands.generic.notFound");
                translatableText.getStyle().setColor(Formatting.RED);
                commandSource.sendMessage(translatableText);
            } else if (command.canUse(this.getServer(), commandSource)) {
                if (j > -1) {
                    List<Entity> list = TargetSelector.select(commandSource, strings[j], Entity.class);
                    String string3 = strings[j];
                    commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, list.size());
                    if (list.isEmpty()) {
                        throw new PlayerNotFoundException("commands.generic.selector.notFound", strings[j]);
                    }

                    for (Entity entity : list) {
                        strings[j] = entity.getUuidString();
                        if (this.run(commandSource, strings, command, string)) {
                            i++;
                        }
                    }

                    strings[j] = string3;
                } else {
                    commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, 1);
                    if (this.run(commandSource, strings, command, string)) {
                        i++;
                    }
                }
            } else {
                TranslatableText translatableText2 = new TranslatableText("commands.generic.permission");
                translatableText2.getStyle().setColor(Formatting.RED);
                commandSource.sendMessage(translatableText2);
            }
        } catch (CommandException commandException) {
            TranslatableText translatableText3 = new TranslatableText(commandException.getMessage(), commandException.getArgs());
            translatableText3.getStyle().setColor(Formatting.RED);
            commandSource.sendMessage(translatableText3);
        }

        commandSource.addResult(CommandResults.Type.SUCCESS_COUNT, i);
        return i;
    }

    protected boolean run(CommandSource commandSource, String[] strings, Command command, String string) {
        try {
            command.run(this.getServer(), commandSource, strings);
            return true;
        } catch (IncorrectUsageException incorrectUsageException) {
            TranslatableText translatableText = new TranslatableText(
                "commands.generic.usage", new TranslatableText(incorrectUsageException.getMessage(), incorrectUsageException.getArgs())
            );
            translatableText.getStyle().setColor(Formatting.RED);
            commandSource.sendMessage(translatableText);
        } catch (CommandException commandException) {
            TranslatableText translatableText2 = new TranslatableText(commandException.getMessage(), commandException.getArgs());
            translatableText2.getStyle().setColor(Formatting.RED);
            commandSource.sendMessage(translatableText2);
        } catch (Throwable throwable) {
            TranslatableText translatableText3 = new TranslatableText("commands.generic.exception");
            translatableText3.getStyle().setColor(Formatting.RED);
            commandSource.sendMessage(translatableText3);
            LOGGER.warn("Couldn't process command: '{}'", new Object[]{string});
        }

        return false;
    }

    protected abstract MinecraftServer getServer();

    public Command register(Command command) {
        this.commandsByName.put(command.getName(), command);
        this.commands.add(command);

        for (String string : command.getAliases()) {
            Command command2 = this.commandsByName.get(string);
            if (command2 == null || !command2.getName().equals(string)) {
                this.commandsByName.put(string, command);
            }
        }

        return command;
    }

    private static String[] getCommandArgs(String[] strings) {
        String[] strings2 = new String[strings.length - 1];
        System.arraycopy(strings, 1, strings2, 0, strings.length - 1);
        return strings2;
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String string, @Nullable BlockPos blockPos) {
        String[] strings = string.split(" ", -1);
        String string2 = strings[0];
        if (strings.length == 1) {
            List<String> list = Lists.newArrayList();

            for (Entry<String, Command> entry : this.commandsByName.entrySet()) {
                if (AbstractCommand.doesStringStartWith(string2, entry.getKey()) && entry.getValue().canUse(this.getServer(), commandSource)) {
                    list.add(entry.getKey());
                }
            }

            return list;
        } else {
            if (strings.length > 1) {
                Command command = this.commandsByName.get(string2);
                if (command != null && command.canUse(this.getServer(), commandSource)) {
                    return command.getSuggestions(this.getServer(), commandSource, getCommandArgs(strings), blockPos);
                }
            }

            return Collections.emptyList();
        }
    }

    @Override
    public List<Command> getAvailableCommands(CommandSource commandSource) {
        List<Command> list = Lists.newArrayList();

        for (Command command : this.commands) {
            if (command.canUse(this.getServer(), commandSource)) {
                list.add(command);
            }
        }

        return list;
    }

    @Override
    public Map<String, Command> getCommands() {
        return this.commandsByName;
    }

    private int getIndexOfTargetSelector(Command command, String[] strings) throws CommandException {
        if (command == null) {
            return -1;
        }

        for (int i = 0; i < strings.length; i++) {
            if (command.hasTargetSelectorAt(strings, i) && TargetSelector.matchesMultiple(strings[i])) {
                return i;
            }
        }

        return -1;
    }
}

