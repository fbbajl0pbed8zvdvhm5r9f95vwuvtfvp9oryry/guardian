package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class TriggerCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "trigger";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.trigger.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 3) {
            throw new IncorrectUsageException("commands.trigger.usage");
        }

        ServerPlayerEntity var3;
        if (var1 instanceof ServerPlayerEntity) {
            var3 = (ServerPlayerEntity)var1;
        } else {
            Entity var4 = var1.getEntity();
            if (!(var4 instanceof ServerPlayerEntity)) {
                throw new CommandException("commands.trigger.invalidPlayer");
            }

            var3 = (ServerPlayerEntity)var4;
        }

        Scoreboard var8 = MinecraftServer.getServer().getWorld(0).getScoreboard();
        ScoreboardObjective var5 = var8.getNullableObjective(var2[0]);
        if (var5 != null && var5.getCriterion() == ScoreboardCriterion.TRIGGER) {
            int var6 = parseInt(var2[2]);
            if (!var8.playerHasObjective(var3.getTranslationKey(), var5)) {
                throw new CommandException("commands.trigger.invalidObjective", var2[0]);
            }

            ScoreboardPlayerScore var7 = var8.getPlayerScore(var3.getTranslationKey(), var5);
            if (var7.isLocked()) {
                throw new CommandException("commands.trigger.disabled", var2[0]);
            }

            if ("set".equals(var2[1])) {
                var7.setScore(var6);
            } else {
                if (!"add".equals(var2[1])) {
                    throw new CommandException("commands.trigger.invalidMode", var2[1]);
                }

                var7.incrementScore(var6);
            }

            var7.setLocked(true);
            if (var3.interactionManager.isCreative()) {
                run(var1, this, "commands.trigger.success", var2[0], var2[1], var2[2]);
            }
        } else {
            throw new CommandException("commands.trigger.invalidObjective", var2[0]);
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            Scoreboard var4 = MinecraftServer.getServer().getWorld(0).getScoreboard();
            ArrayList var5 = Lists.newArrayList();

            for (ScoreboardObjective var7 : var4.getObjectives()) {
                if (var7.getCriterion() == ScoreboardCriterion.TRIGGER) {
                    var5.add(var7.getName());
                }
            }

            return method_2894(var2, var5.toArray(new String[var5.size()]));
        } else {
            return var2.length == 2 ? method_2894(var2, "add", "set") : null;
        }
    }
}

