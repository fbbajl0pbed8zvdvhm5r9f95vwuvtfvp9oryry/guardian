package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.class_1983;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.SyntaxException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.ChatSerializer;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class TellRawCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "tellraw";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.tellraw.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.tellraw.usage");
        }

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        String var4 = method_10706(var2, 1);

        try {
            Text var5 = class_1983.method_7479(var4);
            var3.sendMessage(ChatSerializer.process(var1, var5, var3));
        } catch (JsonParseException var7) {
            Throwable var6 = ExceptionUtils.getRootCause(var7);
            throw new SyntaxException("commands.tellraw.jsonException", var6 == null ? "" : var6.getMessage());
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

