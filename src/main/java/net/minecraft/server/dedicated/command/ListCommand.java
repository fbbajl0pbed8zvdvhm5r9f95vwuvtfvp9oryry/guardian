package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

public class ListCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "list";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.players.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        int var3 = MinecraftServer.getInstance().getPlayerCount();
        var1.sendMessage(new TranslatableText("commands.players.list", var3, MinecraftServer.getInstance().getMaxPlayerCount()));
        var1.sendMessage(new LiteralText(MinecraftServer.getInstance().getPlayerManager().listNames(var2.length > 0 && "uuids".equalsIgnoreCase(var2[0]))));
        var1.addResult(CommandResults__Type.QUERY_RESULT, var3);
    }
}

