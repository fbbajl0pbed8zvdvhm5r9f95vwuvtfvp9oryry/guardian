package net.minecraft.server.command;

import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

public class ListCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "list";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.players.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        int var3 = MinecraftServer.getServer().getCurrentPlayerCount();
        var1.sendMessage(new TranslatableText("commands.players.list", var3, MinecraftServer.getServer().getMaxPlayerCount()));
        var1.sendMessage(new LiteralText(MinecraftServer.getServer().getPlayerManager().method_8226(var2.length > 0 && "uuids".equalsIgnoreCase(var2[0]))));
        var1.method_10786(class_2599.QUERY_RESULT, var3);
    }
}

