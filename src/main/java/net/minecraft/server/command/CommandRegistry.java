package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.Command;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.PlayerSelector;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandRegistry implements CommandRegistryProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map commandMap = Maps.newHashMap();
    private final Set commands = Sets.newHashSet();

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
        if (var5 == null) {
            TranslatableText var8 = new TranslatableText("commands.generic.notFound");
            var8.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var8);
        } else if (var5.isAccessible(var1)) {
            if (var6 > -1) {
                List var14 = PlayerSelector.method_10866(var1, var3[var6], Entity.class);
                String var9 = var3[var6];
                var1.method_10786(class_2599.AFFECTED_ENTITIES, var14.size());

                for (Entity var11 : var14) {
                    var3[var6] = var11.getUuid().toString();
                    if (this.method_10732(var1, var3, var5, var2)) {
                        var7++;
                    }
                }

                var3[var6] = var9;
            } else {
                var1.method_10786(class_2599.AFFECTED_ENTITIES, 1);
                if (this.method_10732(var1, var3, var5, var2)) {
                    var7++;
                }
            }
        } else {
            TranslatableText var15 = new TranslatableText("commands.generic.permission");
            var15.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var15);
        }

        var1.method_10786(class_2599.SUCCESS_COUNT, var7);
        return var7;
    }

    protected boolean method_10732(CommandSource var1, String[] var2, Command var3, String var4) {
        try {
            var3.execute(var1, var2);
            return true;
        } catch (IncorrectUsageException var7) {
            TranslatableText var11 = new TranslatableText("commands.generic.usage", new TranslatableText(var7.getMessage(), var7.getArgs()));
            var11.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var11);
        } catch (CommandException var8) {
            TranslatableText var10 = new TranslatableText(var8.getMessage(), var8.getArgs());
            var10.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var10);
        } catch (Throwable var9) {
            TranslatableText var6 = new TranslatableText("commands.generic.exception");
            var6.getStyle().setFormatting(Formatting.RED);
            var1.sendMessage(var6);
            LOGGER.error("Couldn't process command: '" + var4 + "'", var9);
        }

        return false;
    }

    public Command registerCommand(Command var1) {
        this.commandMap.put(var1.getCommandName(), var1);
        this.commands.add(var1);

        for (String var3 : var1.getAliases()) {
            Command var4 = (Command)this.commandMap.get(var3);
            if (var4 == null || !var4.getCommandName().equals(var3)) {
                this.commandMap.put(var3, var1);
            }
        }

        return var1;
    }

    private static String[] method_3104(String[] var0) {
        String[] var1 = new String[var0.length - 1];
        System.arraycopy(var0, 1, var1, 0, var0.length - 1);
        return var1;
    }

    @Override
    public List getCompletions(CommandSource var1, String var2, BlockPos var3) {
        String[] var4 = var2.split(" ", -1);
        String var5 = var4[0];
        if (var4.length == 1) {
            ArrayList var9 = Lists.newArrayList();

            for (Entry var8 : this.commandMap.entrySet()) {
                if (AbstractCommand.method_2883(var5, (String)var8.getKey()) && ((Command)var8.getValue()).isAccessible(var1)) {
                    var9.add(var8.getKey());
                }
            }

            return var9;
        } else {
            if (var4.length > 1) {
                Command var6 = (Command)this.commandMap.get(var5);
                if (var6 != null && var6.isAccessible(var1)) {
                    return var6.getAutoCompleteHints(var1, method_3104(var4), var3);
                }
            }

            return null;
        }
    }

    @Override
    public List method_3309(CommandSource var1) {
        ArrayList var2 = Lists.newArrayList();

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

