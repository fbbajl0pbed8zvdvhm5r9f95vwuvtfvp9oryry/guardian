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
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandRegistry implements CommandHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map commandsByName = new HashMap();
    private final Set commands = new HashSet();

    @Override
    public int run(CommandSource var1, String var2) {
        var2 = var2.trim();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
        }

        String[] var3 = var2.split(" ");
        String var4 = var3[0];
        var3 = getCommandArgs(var3);
        Command var5 = (Command)this.commandsByName.get(var4);
        int var6 = this.getIndexOfTargetSelector(var5, var3);
        int var7 = 0;

        try {
            if (var5 == null) {
                throw new CommandNotFoundException();
            }

            if (var5.canUse(var1)) {
                if (var6 > -1) {
                    ServerPlayerEntity[] var8 = TargetSelector.select(var1, var3[var6]);
                    String var25 = var3[var6];

                    for (ServerPlayerEntity var13 : var8) {
                        var3[var6] = var13.getName();

                        try {
                            var5.run(var1, var3);
                            var7++;
                        } catch (CommandException var16) {
                            TranslatableText var15 = new TranslatableText(var16.getMessage(), var16.getArgs());
                            var15.getStyle().setColor(Formatting.RED);
                            var1.sendMessage(var15);
                        }
                    }

                    var3[var6] = var25;
                } else {
                    var5.run(var1, var3);
                    var7++;
                }
            } else {
                TranslatableText var22 = new TranslatableText("commands.generic.permission");
                var22.getStyle().setColor(Formatting.RED);
                var1.sendMessage(var22);
            }
        } catch (IncorrectUsageException var17) {
            TranslatableText var24 = new TranslatableText("commands.generic.usage", new TranslatableText(var17.getMessage(), var17.getArgs()));
            var24.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var24);
        } catch (CommandException var18) {
            TranslatableText var23 = new TranslatableText(var18.getMessage(), var18.getArgs());
            var23.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var23);
        } catch (Throwable var19) {
            TranslatableText var9 = new TranslatableText("commands.generic.exception");
            var9.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var9);
            LOGGER.error("Couldn't process command", var19);
        }

        return var7;
    }

    public Command register(Command var1) {
        List var2 = var1.getAliases();
        this.commandsByName.put(var1.getName(), var1);
        this.commands.add(var1);
        if (var2 != null) {
            for (String var4 : var2) {
                Command var5 = (Command)this.commandsByName.get(var4);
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
    public List getSuggestions(CommandSource var1, String var2) {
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
                Command var5 = (Command)this.commandsByName.get(var4);
                if (var5 != null) {
                    return var5.getSuggestions(var1, getCommandArgs(var3));
                }
            }

            return null;
        }
    }

    @Override
    public List getAvailableCommands(CommandSource var1) {
        ArrayList var2 = new ArrayList();

        for (Command var4 : this.commands) {
            if (var4.canUse(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    @Override
    public Map getCommands() {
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

