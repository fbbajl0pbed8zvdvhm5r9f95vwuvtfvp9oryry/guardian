package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class EffectCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "effect";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.effect.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.effect.usage");
        }

        LivingEntity livingEntity = parseEntity(minecraftServer, commandSource, strings[0], LivingEntity.class);
        if (strings[1].equals("clear")) {
            if (livingEntity.getStatusEffects().isEmpty()) {
                throw new CommandException("commands.effect.failure.notActive.all", livingEntity.getName());
            }

            livingEntity.clearStatusEffects();
            sendSuccess(commandSource, this, "commands.effect.success.removed.all", livingEntity.getName());
        } else {
            StatusEffect statusEffect;
            try {
                statusEffect = StatusEffect.byId(parseInt(strings[1], 1));
            } catch (InvalidNumberException invalidNumberException) {
                statusEffect = StatusEffect.get(strings[1]);
            }

            if (statusEffect == null) {
                throw new InvalidNumberException("commands.effect.notFound", strings[1]);
            }

            int i = 600;
            int j = 30;
            int k = 0;
            if (strings.length >= 3) {
                j = parseInt(strings[2], 0, 1000000);
                if (statusEffect.isInstant()) {
                    i = j;
                } else {
                    i = j * 20;
                }
            } else if (statusEffect.isInstant()) {
                i = 1;
            }

            if (strings.length >= 4) {
                k = parseInt(strings[3], 0, 255);
            }

            boolean bl = true;
            if (strings.length >= 5 && "true".equalsIgnoreCase(strings[4])) {
                bl = false;
            }

            if (j > 0) {
                StatusEffectInstance statusEffectInstance = new StatusEffectInstance(statusEffect, i, k, false, bl);
                livingEntity.addStatusEffect(statusEffectInstance);
                sendSuccess(
                    commandSource,
                    this,
                    "commands.effect.success",
                    new TranslatableText(statusEffectInstance.getName()),
                    StatusEffect.getId(statusEffect),
                    k,
                    livingEntity.getName(),
                    j
                );
            } else if (livingEntity.hasStatusEffect(statusEffect)) {
                livingEntity.removeStatusEffect(statusEffect);
                sendSuccess(
                    commandSource, this, "commands.effect.success.removed", new TranslatableText(statusEffect.getTranslationKey()), livingEntity.getName()
                );
            } else {
                throw new CommandException("commands.effect.failure.notActive", new TranslatableText(statusEffect.getTranslationKey()), livingEntity.getName());
            }
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else if (strings.length == 2) {
            return suggestMatching(strings, StatusEffect.REGISTRY.keySet());
        } else {
            return strings.length == 5 ? suggestMatching(strings, "true", "false") : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

