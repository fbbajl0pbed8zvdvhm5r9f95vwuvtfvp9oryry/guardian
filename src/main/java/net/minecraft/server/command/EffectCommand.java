package net.minecraft.server.command;

import java.util.List;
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
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.effect.usage");
        }

        LivingEntity livingEntity = parseEntity(commandSource, strings[0], LivingEntity.class);
        if (strings[1].equals("clear")) {
            if (livingEntity.getStatusEffects().isEmpty()) {
                throw new CommandException("commands.effect.failure.notActive.all", livingEntity.getName());
            }

            livingEntity.clearStatusEffects();
            sendSuccess(commandSource, this, "commands.effect.success.removed.all", livingEntity.getName());
        } else {
            int i;
            try {
                i = parseInt(strings[1], 1);
            } catch (InvalidNumberException invalidNumberException) {
                StatusEffect statusEffect = StatusEffect.get(strings[1]);
                if (statusEffect == null) {
                    throw invalidNumberException;
                }

                i = statusEffect.id;
            }

            int j = 600;
            int k = 30;
            int l = 0;
            if (i >= 0 && i < StatusEffect.BY_ID.length && StatusEffect.BY_ID[i] != null) {
                StatusEffect statusEffect2 = StatusEffect.BY_ID[i];
                if (strings.length >= 3) {
                    k = parseInt(strings[2], 0, 1000000);
                    if (statusEffect2.isInstant()) {
                        j = k;
                    } else {
                        j = k * 20;
                    }
                } else if (statusEffect2.isInstant()) {
                    j = 1;
                }

                if (strings.length >= 4) {
                    l = parseInt(strings[3], 0, 255);
                }

                boolean bl = true;
                if (strings.length >= 5 && "true".equalsIgnoreCase(strings[4])) {
                    bl = false;
                }

                if (k > 0) {
                    StatusEffectInstance statusEffectInstance = new StatusEffectInstance(i, j, l, false, bl);
                    livingEntity.addStatusEffect(statusEffectInstance);
                    sendSuccess(
                        commandSource, this, "commands.effect.success", new TranslatableText(statusEffectInstance.getName()), i, l, livingEntity.getName(), k
                    );
                } else if (livingEntity.hasStatusEffect(i)) {
                    livingEntity.removeStatusEffect(i);
                    sendSuccess(
                        commandSource, this, "commands.effect.success.removed", new TranslatableText(statusEffect2.getTranslationKey()), livingEntity.getName()
                    );
                } else {
                    throw new CommandException(
                        "commands.effect.failure.notActive", new TranslatableText(statusEffect2.getTranslationKey()), livingEntity.getName()
                    );
                }
            } else {
                throw new InvalidNumberException("commands.effect.notFound", i);
            }
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, this.getPlayerNames());
        } else if (strings.length == 2) {
            return suggestMatching(strings, StatusEffect.getKeys());
        } else {
            return strings.length == 5 ? suggestMatching(strings, "true", "false") : null;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

