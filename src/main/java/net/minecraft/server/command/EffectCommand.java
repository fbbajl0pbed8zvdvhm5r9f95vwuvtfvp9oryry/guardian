package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class EffectCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "effect";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.effect.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.effect.usage");
        }

        LivingEntity var3 = (LivingEntity)getEntity(var1, var2[0], LivingEntity.class);
        if (var2[1].equals("clear")) {
            if (var3.getStatusEffectInstances().isEmpty()) {
                throw new CommandException("commands.effect.failure.notActive.all", var3.getTranslationKey());
            }

            var3.clearStatusEffects();
            run(var1, this, "commands.effect.success.removed.all", var3.getTranslationKey());
        } else {
            int var4;
            try {
                var4 = parseClampedInt(var2[1], 1);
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
            if (var4 >= 0 && var4 < StatusEffect.STATUS_EFFECTS.length && StatusEffect.STATUS_EFFECTS[var4] != null) {
                StatusEffect var8 = StatusEffect.STATUS_EFFECTS[var4];
                if (var2.length >= 3) {
                    var12 = parseClampedInt(var2[2], 0, 1000000);
                    if (var8.isInstant()) {
                        var5 = var12;
                    } else {
                        var5 = var12 * 20;
                    }
                } else if (var8.isInstant()) {
                    var5 = 1;
                }

                if (var2.length >= 4) {
                    var7 = parseClampedInt(var2[3], 0, 255);
                }

                boolean var9 = true;
                if (var2.length >= 5 && "true".equalsIgnoreCase(var2[4])) {
                    var9 = false;
                }

                if (var12 > 0) {
                    StatusEffectInstance var10 = new StatusEffectInstance(var4, var5, var7, false, var9);
                    var3.addStatusEffect(var10);
                    run(var1, this, "commands.effect.success", new TranslatableText(var10.getTranslationKey()), var4, var7, var3.getTranslationKey(), var12);
                } else if (var3.hasStatusEffect(var4)) {
                    var3.method_6149(var4);
                    run(var1, this, "commands.effect.success.removed", new TranslatableText(var8.getTranslationKey()), var3.getTranslationKey());
                } else {
                    throw new CommandException("commands.effect.failure.notActive", new TranslatableText(var8.getTranslationKey()), var3.getTranslationKey());
                }
            } else {
                throw new InvalidNumberException("commands.effect.notFound", var4);
            }
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_4729());
        } else if (var2.length == 2) {
            return method_10708(var2, StatusEffect.method_10923());
        } else {
            return var2.length == 5 ? method_2894(var2, "true", "false") : null;
        }
    }

    protected String[] method_4729() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

