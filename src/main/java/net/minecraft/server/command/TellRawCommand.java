package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class TellRawCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "tellraw";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.tellraw.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.tellraw.usage");
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        String var4 = parseString(var2, 1);

        try {
            Text var5 = Text__Serializer.fromJson(var4);
            var3.sendMessage(TextUtils.updateForEntity(var1, var5, var3));
        } catch (JsonParseException var7) {
            Throwable var6 = ExceptionUtils.getRootCause(var7);
            throw new CommandSyntaxException("commands.tellraw.jsonException", var6 == null ? "" : var6.getMessage());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

