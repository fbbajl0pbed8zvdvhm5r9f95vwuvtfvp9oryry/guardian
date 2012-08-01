package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

public class GiveCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "give";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.give.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 2) {
            PlayerEntity var3 = this.method_3785(var2[0]);
            int var4 = method_2888(var1, var2[1], 1);
            int var5 = 1;
            int var6 = 0;
            if (Item.ITEMS[var4] == null) {
                throw new InvalidNumberException("commands.give.notFound", var4);
            }

            if (var2.length >= 3) {
                var5 = getClampedInt(var1, var2[2], 1, 64);
            }

            if (var2.length >= 4) {
                var6 = getInt(var1, var2[3]);
            }

            ItemStack var7 = new ItemStack(var4, var5, var6);
            var3.dropStack(var7);
            method_2890(var1, "commands.give.success", Item.ITEMS[var4].getName(var7), var4, var5, var3.getTranslationKey());
        } else {
            throw new IncorrectUsageException("commands.give.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, this.method_3786()) : null;
    }

    protected PlayerEntity method_3785(String var1) {
        ServerPlayerEntity var2 = MinecraftServer.getServer().getPlayerManager().getPlayer(var1);
        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    protected String[] method_3786() {
        return MinecraftServer.getServer().getPlayerNames();
    }
}

