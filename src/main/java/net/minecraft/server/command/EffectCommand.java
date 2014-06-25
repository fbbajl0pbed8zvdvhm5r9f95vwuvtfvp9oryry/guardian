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
    public String getUsage(CommandSource var1) {
        return "commands.effect.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.effect.usage");
        }

        LivingEntity var3 = (LivingEntity)parseEntity(var1, var2[0], LivingEntity.class);
        if (var2[1].equals("clear")) {
            if (var3.getStatusEffects().isEmpty()) {
                throw new CommandException("commands.effect.failure.notActive.all", var3.getName());
            }

            var3.clearStatusEffects();
            sendSuccess(var1, this, "commands.effect.success.removed.all", var3.getName());
        } else {
            int var4 = parseInt(var2[1], 1);
            int var5 = 600;
            int var6 = 30;
            int var7 = 0;
            if (var4 >= 0 && var4 < StatusEffect.BY_ID.length && StatusEffect.BY_ID[var4] != null) {
                if (var2.length >= 3) {
                    var6 = parseInt(var2[2], 0, 1000000);
                    if (StatusEffect.BY_ID[var4].isInstant()) {
                        var5 = var6;
                    } else {
                        var5 = var6 * 20;
                    }
                } else if (StatusEffect.BY_ID[var4].isInstant()) {
                    var5 = 1;
                }

                if (var2.length >= 4) {
                    var7 = parseInt(var2[3], 0, 255);
                }

                boolean var8 = true;
                if (var2.length >= 5 && "true".equalsIgnoreCase(var2[4])) {
                    var8 = false;
                }

                if (var6 > 0) {
                    StatusEffectInstance var9 = new StatusEffectInstance(var4, var5, var7, false, var8);
                    var3.addStatusEffect(var9);
                    sendSuccess(var1, this, "commands.effect.success", new TranslatableText(var9.getName()), var4, var7, var3.getName(), var6);
                } else if (var3.hasStatusEffect(var4)) {
                    var3.removeStatusEffect(var4);
                    sendSuccess(
                        var1, this, "commands.effect.success.removed", new TranslatableText(StatusEffect.BY_ID[var4].getTranslationKey()), var3.getName()
                    );
                } else {
                    throw new CommandException(
                        "commands.effect.failure.notActive", new TranslatableText(StatusEffect.BY_ID[var4].getTranslationKey()), var3.getName()
                    );
                }
            } else {
                throw new InvalidNumberException("commands.effect.notFound", var4);
            }
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, this.getPlayerNames());
        } else {
            return var2.length == 5 ? suggestMatching(var2, "true", "false") : null;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

