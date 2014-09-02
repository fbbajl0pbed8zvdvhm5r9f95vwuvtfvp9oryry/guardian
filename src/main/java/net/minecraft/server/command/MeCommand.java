package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class MeCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "me";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.me.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.me.usage");
        }

        Text var3 = method_8406(var1, var2, 0, !(var1 instanceof PlayerEntity));
        MinecraftServer.getServer().getPlayerManager().sendToAll(new TranslatableText("chat.type.emote", var1.getName(), var3));
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }
}

