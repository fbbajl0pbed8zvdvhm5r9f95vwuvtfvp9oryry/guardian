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
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.PlayerSelector;

public class CommandRegistry implements CommandRegistryProvider {
    private final Map commandMap = new HashMap();
    private final Set commands = new HashSet();

    @Override
    public void executeCommand(CommandSource var1, String var2) {
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
        }

        String[] var3 = var2.split(" ");
        String var4 = var3[0];
        var3 = method_3104(var3);
        Command var5 = (Command)this.commandMap.get(var4);
        int var6 = this.method_4642(var5, var3);

        try {
            if (var5 == null) {
                throw new NotFoundException();
            }

            if (var5.isAccessible(var1)) {
                if (var6 > -1) {
                    ServerPlayerEntity[] var7 = PlayerSelector.selectPlayers(var1, var3[var6]);
                    String var8 = var3[var6];

                    for (ServerPlayerEntity var12 : var7) {
                        var3[var6] = var12.getTranslationKey();

                        try {
                            var5.execute(var1, var3);
                        } catch (PlayerNotFoundException var14) {
                            var1.method_3331("§c" + var1.translate(var14.getMessage(), var14.getArgs()));
                        }
                    }

                    var3[var6] = var8;
                } else {
                    var5.execute(var1, var3);
                }
            } else {
                var1.method_3331("§cYou do not have permission to use this command.");
            }
        } catch (IncorrectUsageException var15) {
            var1.method_3331("§c" + var1.translate("commands.generic.usage", var1.translate(var15.getMessage(), var15.getArgs())));
        } catch (CommandException var16) {
            var1.method_3331("§c" + var1.translate(var16.getMessage(), var16.getArgs()));
        } catch (Throwable var17) {
            var1.method_3331("§c" + var1.translate("commands.generic.exception"));
            var17.printStackTrace();
        }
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
            if (var1.method_4674(var3) && PlayerSelector.method_4088(var2[var3])) {
                return var3;
            }
        }

        return -1;
    }
}

