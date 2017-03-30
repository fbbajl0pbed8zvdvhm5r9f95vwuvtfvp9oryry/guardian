package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.CriterionProgress;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class AdvancementCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "advancement";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.advancement.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.advancement.usage");
        }

        if ("grant".equals(strings[0])) {
            if (strings.length == 3) {
                if (!"*".equals(strings[2])) {
                    this.m_91172749(commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]));
                }
            } else {
                if (strings.length != 4) {
                    throw new IncorrectUsageException("commands.advancement.grant.usage");
                }

                this.m_94945064(
                    commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]), strings[3]
                );
            }
        } else if ("revoke".equals(strings[0])) {
            if (strings.length == 3) {
                this.m_76518624(commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]));
            } else {
                if (strings.length != 4) {
                    throw new IncorrectUsageException("commands.advancement.revoke.usage");
                }

                this.m_31709583(
                    commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]), strings[3]
                );
            }
        } else {
            if (!"test".equals(strings[0])) {
                throw new IncorrectUsageException("commands.advancement.usage");
            }

            if (strings.length == 3) {
                this.test(commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]));
            } else {
                if (strings.length != 4) {
                    throw new IncorrectUsageException("commands.advancement.test.usage");
                }

                this.test(commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]), strings[3]);
            }
        }
    }

    private void m_94945064(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) throws CommandException {
        PlayerAdvancements playerAdvancements = serverPlayerEntity.getAdvancements();
        if (!advancement.getCriteria().containsKey(string)) {
            throw new CommandException("commands.advancement.criterionNotFound", advancement.getId(), string);
        }

        if (!playerAdvancements.award(advancement, string)) {
            throw new CommandException("commands.advancement.grant.criterion.alreadyDone", string, advancement.getId(), serverPlayerEntity.getName());
        }

        sendSuccess(commandSource, this, "commands.advancement.grant.criterion.success", string, advancement.getId(), serverPlayerEntity.getName());
    }

    private void m_91172749(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement) throws CommandException {
        AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
        if (advancementProgress.isComplete()) {
            throw new CommandException("commands.advancement.grant.advancement.alreadyDone", advancement.getId(), serverPlayerEntity.getName());
        }

        for (String string : advancementProgress.getIncompleteCriteria()) {
            serverPlayerEntity.getAdvancements().award(advancement, string);
        }

        sendSuccess(commandSource, this, "commands.advancement.grant.advancement.success", advancement.getId(), serverPlayerEntity.getName());
    }

    private void m_31709583(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) throws CommandException {
        PlayerAdvancements playerAdvancements = serverPlayerEntity.getAdvancements();
        if (!advancement.getCriteria().containsKey(string)) {
            throw new CommandException("commands.advancement.criterionNotFound", advancement.getId(), string);
        }

        if (!playerAdvancements.revoke(advancement, string)) {
            throw new CommandException("commands.advancement.revoke.criterion.notDone", string, advancement.getId(), serverPlayerEntity.getName());
        }

        sendSuccess(commandSource, this, "commands.advancement.revoke.criterion.success", string, advancement.getId(), serverPlayerEntity.getName());
    }

    private void m_76518624(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement) throws CommandException {
        AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
        if (!advancementProgress.hasProgress()) {
            throw new CommandException("commands.advancement.revoke.advancement.notDone", advancement.getId(), serverPlayerEntity.getName());
        }

        for (String string : advancementProgress.getCompleteCriteria()) {
            serverPlayerEntity.getAdvancements().revoke(advancement, string);
        }

        sendSuccess(commandSource, this, "commands.advancement.revoke.advancement.success", advancement.getId(), serverPlayerEntity.getName());
    }

    private void test(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) throws CommandException {
        PlayerAdvancements playerAdvancements = serverPlayerEntity.getAdvancements();
        CriterionProgress criterionProgress = playerAdvancements.getProgress(advancement).getCriterion(string);
        if (criterionProgress == null) {
            throw new CommandException("commands.advancement.criterionNotFound", advancement.getId(), string);
        }

        if (!criterionProgress.isComplete()) {
            throw new CommandException("commands.advancement.test.criterion.notDone", string, advancement.getId(), serverPlayerEntity.getName());
        }

        sendSuccess(commandSource, this, "commands.advancement.test.criterion.success", string, advancement.getId(), serverPlayerEntity.getName());
    }

    private void test(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement) throws CommandException {
        AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
        if (!advancementProgress.isComplete()) {
            throw new CommandException("commands.advancement.test.advancement.notDone", advancement.getId(), serverPlayerEntity.getName());
        }

        sendSuccess(commandSource, this, "commands.advancement.revoke.advancement.success", advancement.getId(), serverPlayerEntity.getName());
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "grant", "revoke", "test");
        }

        if ("grant".equals(strings[0]) || "revoke".equals(strings[0]) || "test".equals(strings[0])) {
            if (strings.length == 2) {
                return suggestMatching(strings, minecraftServer.getPlayerNames());
            }

            if (strings.length == 3) {
                List<String> list = Lists.newArrayList();

                for (Advancement advancement : minecraftServer.getAdvancements().getAll()) {
                    list.add(advancement.getId().toString());
                }

                return suggestMatching(strings, list);
            }

            if (strings.length == 4) {
                Advancement advancement2 = minecraftServer.getAdvancements().get(new Identifier(strings[2]));
                if (advancement2 != null) {
                    return suggestMatching(strings, advancement2.getCriteria().keySet());
                }
            }
        }

        return Collections.emptyList();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return strings.length > 1 && ("grant".equals(strings[0]) || "revoke".equals(strings[0]) || "test".equals(strings[0])) && i == 1;
    }

    public static Advancement parseAdvancement(MinecraftServer minecraftServer, String string) throws CommandException {
        Advancement advancement = minecraftServer.getAdvancements().get(new Identifier(string));
        if (advancement == null) {
            throw new CommandException("commands.advancement.advancementNotFound", string);
        } else {
            return advancement;
        }
    }
}

