package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;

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

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        if (var2[1].equals("clear")) {
            if (var3.getStatusEffectInstances().isEmpty()) {
                throw new CommandException("commands.effect.failure.notActive.all", var3.getTranslationKey());
            }

            var3.clearStatusEffects();
            method_2890(var1, "commands.effect.success.removed.all", var3.getTranslationKey());
        } else {
            int var4 = method_2888(var1, var2[1], 1);
            int var5 = 600;
            int var6 = 30;
            int var7 = 0;
            if (var4 < 0 || var4 >= StatusEffect.STATUS_EFFECTS.length || StatusEffect.STATUS_EFFECTS[var4] == null) {
                throw new InvalidNumberException("commands.effect.notFound", var4);
            }

            if (var2.length >= 3) {
                var6 = getClampedInt(var1, var2[2], 0, 1000000);
                if (StatusEffect.STATUS_EFFECTS[var4].isInstant()) {
                    var5 = var6;
                } else {
                    var5 = var6 * 20;
                }
            } else if (StatusEffect.STATUS_EFFECTS[var4].isInstant()) {
                var5 = 1;
            }

            if (var2.length >= 4) {
                var7 = getClampedInt(var1, var2[3], 0, 255);
            }

            if (var6 == 0) {
                if (!var3.hasStatusEffect(var4)) {
                    throw new CommandException(
                        "commands.effect.failure.notActive",
                        ChatMessage.createTranslateMessage(StatusEffect.STATUS_EFFECTS[var4].getTranslationKey()),
                        var3.getTranslationKey()
                    );
                }

                var3.method_6149(var4);
                method_2890(
                    var1,
                    "commands.effect.success.removed",
                    ChatMessage.createTranslateMessage(StatusEffect.STATUS_EFFECTS[var4].getTranslationKey()),
                    var3.getTranslationKey()
                );
            } else {
                StatusEffectInstance var8 = new StatusEffectInstance(var4, var5, var7);
                var3.addStatusEffect(var8);
                method_2890(
                    var1, "commands.effect.success", ChatMessage.createTranslateMessage(var8.getTranslationKey()), var4, var7, var3.getTranslationKey(), var6
                );
            }
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, this.method_4729()) : null;
    }

    protected String[] method_4729() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

