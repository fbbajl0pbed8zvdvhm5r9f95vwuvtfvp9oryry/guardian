package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;

public class ClearCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "clear";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.clear.usage";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = var2.length == 0 ? getAsPlayer(var1) : getPlayer(var1, var2[0]);
        Item var4 = var2.length >= 2 ? getItem(var1, var2[1]) : null;
        int var5 = var2.length >= 3 ? method_2888(var1, var2[2], 0) : -1;
        if (var2.length >= 2 && var4 == null) {
            throw new CommandException("commands.clear.failure", var3.getTranslationKey());
        }

        int var6 = var3.inventory.method_8421(var4, var5);
        var3.playerScreenHandler.sendContentUpdates();
        if (!var3.abilities.creativeMode) {
            var3.method_2158();
        }

        if (var6 == 0) {
            throw new CommandException("commands.clear.failure", var3.getTranslationKey());
        }

        method_2890(var1, "commands.clear.success", var3.getTranslationKey(), var6);
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_4402());
        } else {
            return var2.length == 2 ? method_2893(var2, Item.REGISTRY.keySet()) : null;
        }
    }

    protected String[] method_4402() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

