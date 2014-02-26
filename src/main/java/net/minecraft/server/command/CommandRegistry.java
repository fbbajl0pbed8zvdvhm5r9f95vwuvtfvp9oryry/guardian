package net.minecraft.server.command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.Command;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.NotFoundException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.PlayerSelector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandRegistry implements CommandRegistryProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map commandMap = new HashMap();
    private final Set commands = new HashSet();

    @Override
    public int execute(CommandSource var1, String var2) {
        var2 = var2.trim();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
        }

        String[] var3 = var2.split(" ");
        String var4 = var3[0];
        var3 = method_3104(var3);
        Command var5 = (Command)this.commandMap.get(var4);
        int var6 = this.method_4642(var5, var3);
        int var7 = 0;

        try {
            if (var5 == null) {
                throw new NotFoundException();
            }

            if (var5.isAccessible(var1)) {
                if (var6 > -1) {
                    ServerPlayerEntity[] var8 = PlayerSelector.selectPlayers(var1, var3[var6]);
                    String var26 = var3[var6];

                    for (ServerPlayerEntity var13 : var8) {
                        var3[var6] = var13.getTranslationKey();

                        try {
                            var5.execute(var1, var3);
                            var7++;
                        } catch (CommandException var17) {
                            TranslatableText var15 = new TranslatableText(var17.getMessage(), var17.getArgs());
                            var15.getStyle().setFormatting(Formatting.RED);
                            var1.sendMessage(var15);
                        }
                    }

                    var3[var6] = var26;
                } else {
                    try {
                        var5.execute(var1, var3);
                        var7++;
                    } catch (CommandException var16) {
                        TranslatableText var27 = new TranslatableText(var16.getMessage(), var16.getArgs());
                        var27.getStyle().setFormatting(Formatting.RED);
                        var1.sendMessage(var27);
                    }
                }
            } else {
                TranslatableText var23 = new TranslatableText("commands.generic.permission");
                var23.getStyle().setFormatting(Formatting.RED);
                var1.sendMessage(var23);
            }
        } catch (IncorrectUsageException var18) {
            TranslatableText var25 = new TranslatableText("commands.generic.usage", new TranslatableText(var18.getMessage(), var18.getArgs()));
            var25.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var25);
        } catch (CommandException var19) {
            TranslatableText var24 = new TranslatableText(var19.getMessage(), var19.getArgs());
            var24.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var24);
        } catch (Throwable var20) {
            TranslatableText var9 = new TranslatableText("commands.generic.exception");
            var9.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var9);
            LOGGER.error("Couldn't process command: '" + var2 + "'", var20);
        }

        return var7;
    }

    public Command registerCommand(Command var1) {
        List var2 = var1.getAliases();
        this.commandMap.put(var1.getCommandName(), var1);
        this.commands.add(var1);
        if (var2 != null) {
            for (String var4 : var2) {
                Command var5 = (Command)this.commandMap.get(var4);
                if (var5 == null || !var5.getCommandName().equals(var4)) {
                    this.commandMap.put(var4, var1);
                }
            }
        }

        return var1;
    }

    private static String[] method_3104(String[] var0) {
        String[] var1 = new String[var0.length - 1];

        for (int var2 = 1; var2 < var0.length; var2++) {
            var1[var2 - 1] = var0[var2];
        }

        return var1;
    }

    @Override
    public List method_3311(CommandSource var1, String var2) {
        String[] var3 = var2.split(" ", -1);
        String var4 = var3[0];
        if (var3.length == 1) {
            ArrayList var8 = new ArrayList();

            for (Entry var7 : this.commandMap.entrySet()) {
                if (AbstractCommand.method_2883(var4, (String)var7.getKey()) && ((Command)var7.getValue()).isAccessible(var1)) {
                    var8.add(var7.getKey());
                }
            }

            return var8;
        } else {
            if (var3.length > 1) {
                Command var5 = (Command)this.commandMap.get(var4);
                if (var5 != null) {
                    return var5.method_3276(var1, method_3104(var3));
                }
            }

            return null;
        }
    }

    @Override
    public List method_3309(CommandSource var1) {
        ArrayList var2 = new ArrayList();

        for (Command var4 : this.commands) {
            if (var4.isAccessible(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    @Override
    public Map getCommandMap() {
        return this.commandMap;
    }

    private int method_4642(Command var1, String[] var2) {
        if (var1 == null) {
            return -1;
        }

        for (int var3 = 0; var3 < var2.length; var3++) {
            if (var1.isUsernameAtIndex(var2, var3) && PlayerSelector.method_4088(var2[var3])) {
                return var3;
            }
        }

        return -1;
    }
}

