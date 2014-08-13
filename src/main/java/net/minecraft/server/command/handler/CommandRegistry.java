package net.minecraft.server.command.handler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.Command;
import net.minecraft.server.command.TargetSelector;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandRegistry implements CommandHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map commandsByName = Maps.newHashMap();
    private final Set commands = Sets.newHashSet();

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
        if (var5 == null) {
            TranslatableText var8 = new TranslatableText("commands.generic.notFound");
            var8.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var8);
        } else if (var5.canUse(var1)) {
            if (var6 > -1) {
                List var14 = TargetSelector.select(var1, var3[var6], Entity.class);
                String var9 = var3[var6];
                var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, var14.size());

                for (Entity var11 : var14) {
                    var3[var6] = var11.getUuid().toString();
                    if (this.run(var1, var3, var5, var2)) {
                        var7++;
                    }
                }

                var3[var6] = var9;
            } else {
                var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, 1);
                if (this.run(var1, var3, var5, var2)) {
                    var7++;
                }
            }
        } else {
            TranslatableText var15 = new TranslatableText("commands.generic.permission");
            var15.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var15);
        }

        var1.addResult(CommandResults__Type.SUCCESS_COUNT, var7);
        return var7;
    }

    protected boolean run(CommandSource var1, String[] var2, Command var3, String var4) {
        try {
            var3.run(var1, var2);
            return true;
        } catch (IncorrectUsageException var7) {
            TranslatableText var11 = new TranslatableText("commands.generic.usage", new TranslatableText(var7.getMessage(), var7.getArgs()));
            var11.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var11);
        } catch (CommandException var8) {
            TranslatableText var10 = new TranslatableText(var8.getMessage(), var8.getArgs());
            var10.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var10);
        } catch (Throwable var9) {
            TranslatableText var6 = new TranslatableText("commands.generic.exception");
            var6.getStyle().setColor(Formatting.RED);
            var1.sendMessage(var6);
            LOGGER.error("Couldn't process command: '" + var4 + "'", var9);
        }

        return false;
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
        System.arraycopy(var0, 1, var1, 0, var0.length - 1);
        return var1;
    }

    @Override
    public List getSuggestions(CommandSource var1, String var2, BlockPos var3) {
        String[] var4 = var2.split(" ", -1);
        String var5 = var4[0];
        if (var4.length == 1) {
            ArrayList var9 = Lists.newArrayList();

            for (Entry var8 : this.commandsByName.entrySet()) {
                if (AbstractCommand.doesStringStartWith(var5, (String)var8.getKey()) && ((Command)var8.getValue()).canUse(var1)) {
                    var9.add(var8.getKey());
                }
            }

            return var9;
        } else {
            if (var4.length > 1) {
                Command var6 = (Command)this.commandsByName.get(var5);
                if (var6 != null && var6.canUse(var1)) {
                    return var6.getSuggestions(var1, getCommandArgs(var4), var3);
                }
            }

            return null;
        }
    }

    @Override
    public List getAvailableCommands(CommandSource var1) {
        ArrayList var2 = Lists.newArrayList();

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

