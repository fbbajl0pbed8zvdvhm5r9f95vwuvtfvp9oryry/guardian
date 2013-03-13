package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class ClearCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "clear";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.clear.usage");
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = var2.length == 0 ? getAsPlayer(var1) : getPlayer(var1, var2[0]);
        int var4 = var2.length >= 2 ? method_2888(var1, var2[1], 1) : -1;
        int var5 = var2.length >= 3 ? method_2888(var1, var2[2], 0) : -1;
        int var6 = var3.inventory.method_4569(var4, var5);
        var3.playerScreenHandler.sendContentUpdates();
        if (var6 == 0) {
            throw new CommandException("commands.clear.failure", var3.getTranslationKey());
        }

        method_2890(var1, "commands.clear.success", var3.getTranslationKey(), var6);
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, this.method_4402()) : null;
    }

    protected String[] method_4402() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

