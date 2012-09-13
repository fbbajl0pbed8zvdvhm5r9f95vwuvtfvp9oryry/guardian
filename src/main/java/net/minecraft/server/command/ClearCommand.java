package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class ClearCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "clear";
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.clear.usage");
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        ServerPlayerEntity var3 = var2.length == 0 ? asPlayer(var1) : parsePlayer(var1, var2[0]);
        int var4 = var3.inventory.removeAll();
        sendSuccess(var1, "commands.clear.success", var3.getName(), var4);
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, this.getPlayerNames()) : null;
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(int var1) {
        return var1 == 0;
    }
}

