package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class MeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "me";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.me.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.me.usage");
        }

        Text var3 = parseText(var1, var2, 0, !(var1 instanceof PlayerEntity));
        MinecraftServer.getInstance().getPlayerManager().sendSystemMessage(new TranslatableText("chat.type.emote", var1.getDisplayName(), var3));
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }
}

