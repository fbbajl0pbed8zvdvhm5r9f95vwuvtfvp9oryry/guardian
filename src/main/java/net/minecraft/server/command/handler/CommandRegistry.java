package net.minecraft.server.command.handler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.Command;
import net.minecraft.server.command.TargetSelector;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandNotFoundException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;

public class CommandRegistry implements CommandHandler {
    private final Map<String, Command> commandsByName = new HashMap<>();
    private final Set<Command> commands = new HashSet<>();

    @Override
    public int run(CommandSource var1, String var2) {
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
        }

        String[] var3 = var2.split(" ");
        String var4 = var3[0];
        var3 = getCommandArgs(var3);
        Command var5 = this.commandsByName.get(var4);
        int var6 = this.getIndexOfTargetSelector(var5, var3);
        int var7 = 0;

        try {
            if (var5 == null) {
                throw new CommandNotFoundException();
            }

            if (var5.canUse(var1)) {
                if (var6 > -1) {
                    ServerPlayerEntity[] var8 = TargetSelector.select(var1, var3[var6]);
                    String var9 = var3[var6];

                    for (ServerPlayerEntity var13 : var8) {
                        var3[var6] = var13.getName();

                        try {
                            var5.run(var1, var3);
                            var7++;
                        } catch (PlayerNotFoundException var15) {
                            var1.sendMessage(Formatting.RED + var1.sendMessage(var15.getMessage(), var15.getArgs()));
                        }
                    }

                    var3[var6] = var9;
                } else {
                    var5.run(var1, var3);
                    var7++;
                }
            } else {
                var1.sendMessage("" + Formatting.RED + "You do not have permission to use this command.");
            }
        } catch (IncorrectUsageException var16) {
            var1.sendMessage(Formatting.RED + var1.sendMessage("commands.generic.usage", var1.sendMessage(var16.getMessage(), var16.getArgs())));
        } catch (CommandException var17) {
            var1.sendMessage(Formatting.RED + var1.sendMessage(var17.getMessage(), var17.getArgs()));
        } catch (Throwable var18) {
            var1.sendMessage(Formatting.RED + var1.sendMessage("commands.generic.exception"));
            var18.printStackTrace();
        }

        return var7;
    }

    public Command register(Command var1) {
        List var2 = var1.getAliases();
        this.commandsByName.put(var1.getName(), var1);
        this.commands.add(var1);
        if (var2 != null) {
            for (String var4 : var2) {
                Command var5 = this.commandsByName.get(var4);
                if (var5 == null || !var5.getName().equals(var4)) {
                    this.commandsByName.put(var4, var1);
                }
            }
        }

        return var1;
    }

    private static String[] getCommandArgs(String[] var0) {
        String[] var1 = new String[var0.length - 1];

        for (int var2 = 1; var2 < var0.length; var2++) {
            var1[var2 - 1] = var0[var2];
        }

        return var1;
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String var2) {
        String[] var3 = var2.split(" ", -1);
        String var4 = var3[0];
        if (var3.length == 1) {
            ArrayList var8 = new ArrayList();

            for (Entry var7 : this.commandsByName.entrySet()) {
                if (AbstractCommand.doesStringStartWith(var4, (String)var7.getKey()) && ((Command)var7.getValue()).canUse(var1)) {
                    var8.add(var7.getKey());
                }
            }

            return var8;
        } else {
            if (var3.length > 1) {
                Command var5 = this.commandsByName.get(var4);
                if (var5 != null) {
                    return var5.getSuggestions(var1, getCommandArgs(var3));
                }
            }

            return null;
        }
    }

    @Override
    public List<Command> getAvailableCommands(CommandSource var1) {
        ArrayList var2 = new ArrayList();

        for (Command var4 : this.commands) {
            if (var4.canUse(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    @Override
    public Map<String, Command> getCommands() {
        return this.commandsByName;
    }

    private int getIndexOfTargetSelector(Command var1, String[] var2) {
        if (var1 == null) {
            return -1;
        }

        for (int var3 = 0; var3 < var2.length; var3++) {
            if (var1.hasTargetSelectorAt(var2, var3) && TargetSelector.matchesMultiple(var2[var3])) {
                return var3;
            }
        }

        return -1;
    }
}

