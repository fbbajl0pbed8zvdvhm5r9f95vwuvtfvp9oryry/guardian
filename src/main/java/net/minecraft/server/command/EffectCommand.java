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
            int var4;
            try {
                var4 = parseInt(var2[1], 1);
            } catch (InvalidNumberException var11) {
                StatusEffect var6 = StatusEffect.get(var2[1]);
                if (var6 == null) {
                    throw var11;
                }

                var4 = var6.id;
            }

            int var5 = 600;
            int var12 = 30;
            int var7 = 0;
            if (var4 >= 0 && var4 < StatusEffect.BY_ID.length && StatusEffect.BY_ID[var4] != null) {
                StatusEffect var8 = StatusEffect.BY_ID[var4];
                if (var2.length >= 3) {
                    var12 = parseInt(var2[2], 0, 1000000);
                    if (var8.isInstant()) {
                        var5 = var12;
                    } else {
                        var5 = var12 * 20;
                    }
                } else if (var8.isInstant()) {
                    var5 = 1;
                }

                if (var2.length >= 4) {
                    var7 = parseInt(var2[3], 0, 255);
                }

                boolean var9 = true;
                if (var2.length >= 5 && "true".equalsIgnoreCase(var2[4])) {
                    var9 = false;
                }

                if (var12 > 0) {
                    StatusEffectInstance var10 = new StatusEffectInstance(var4, var5, var7, false, var9);
                    var3.addStatusEffect(var10);
                    sendSuccess(var1, this, "commands.effect.success", new TranslatableText(var10.getName()), var4, var7, var3.getName(), var12);
                } else if (var3.hasStatusEffect(var4)) {
                    var3.removeStatusEffect(var4);
                    sendSuccess(var1, this, "commands.effect.success.removed", new TranslatableText(var8.getTranslationKey()), var3.getName());
                } else {
                    throw new CommandException("commands.effect.failure.notActive", new TranslatableText(var8.getTranslationKey()), var3.getName());
                }
            } else {
                throw new InvalidNumberException("commands.effect.notFound", var4);
            }
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, this.getPlayerNames());
        } else if (var2.length == 2) {
            return suggestMatching(var2, StatusEffect.getKeys());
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

