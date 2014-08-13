package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket__Type;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TitleCommand extends AbstractCommand {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public String getName() {
        return "title";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.title.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.title.usage");
        }

        if (var2.length < 3) {
            if ("title".equals(var2[1]) || "subtitle".equals(var2[1])) {
                throw new IncorrectUsageException("commands.title.usage.title");
            }

            if ("times".equals(var2[1])) {
                throw new IncorrectUsageException("commands.title.usage.times");
            }
        }

        ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
        TitlesS2CPacket__Type var4 = TitlesS2CPacket__Type.byName(var2[1]);
        if (var4 != TitlesS2CPacket__Type.CLEAR && var4 != TitlesS2CPacket__Type.RESET) {
            if (var4 == TitlesS2CPacket__Type.TIMES) {
                if (var2.length != 5) {
                    throw new IncorrectUsageException("commands.title.usage");
                }

                int var11 = parseInt(var2[2]);
                int var12 = parseInt(var2[3]);
                int var13 = parseInt(var2[4]);
                TitlesS2CPacket var14 = new TitlesS2CPacket(var11, var12, var13);
                var3.networkHandler.sendPacket(var14);
                sendSuccess(var1, this, "commands.title.success");
            } else {
                if (var2.length < 3) {
                    throw new IncorrectUsageException("commands.title.usage");
                }

                String var10 = parseString(var2, 2);

                Text var6;
                try {
                    var6 = Text__Serializer.fromJson(var10);
                } catch (JsonParseException var9) {
                    Throwable var8 = ExceptionUtils.getRootCause(var9);
                    throw new CommandSyntaxException("commands.tellraw.jsonException", var8 == null ? "" : var8.getMessage());
                }

                TitlesS2CPacket var7 = new TitlesS2CPacket(var4, TextUtils.updateForEntity(var1, var6, var3));
                var3.networkHandler.sendPacket(var7);
                sendSuccess(var1, this, "commands.title.success");
            }
        } else {
            if (var2.length != 2) {
                throw new IncorrectUsageException("commands.title.usage");
            }

            TitlesS2CPacket var5 = new TitlesS2CPacket(var4, null);
            var3.networkHandler.sendPacket(var5);
            sendSuccess(var1, this, "commands.title.success");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
        } else {
            return var2.length == 2 ? suggestMatching(var2, TitlesS2CPacket__Type.getNames()) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

