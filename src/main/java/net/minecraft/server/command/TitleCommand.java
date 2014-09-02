package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.class_1983;
import net.minecraft.class_2586;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.SyntaxException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.ChatSerializer;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TitleCommand extends AbstractCommand {
    private static final Logger field_11422 = LogManager.getLogger();

    @Override
    public String getCommandName() {
        return "title";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.title.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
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

        ServerPlayerEntity var3 = getPlayer(var1, var2[0]);
        class_2586 var4 = class_2586.method_10692(var2[1]);
        if (var4 != class_2586.CLEAR && var4 != class_2586.RESET) {
            if (var4 == class_2586.TIMES) {
                if (var2.length != 5) {
                    throw new IncorrectUsageException("commands.title.usage");
                }

                int var11 = parseInt(var2[2]);
                int var12 = parseInt(var2[3]);
                int var13 = parseInt(var2[4]);
                TitleS2CPacket var14 = new TitleS2CPacket(var11, var12, var13);
                var3.networkHandler.sendPacket(var14);
                run(var1, this, "commands.title.success");
            } else {
                if (var2.length < 3) {
                    throw new IncorrectUsageException("commands.title.usage");
                }

                String var10 = method_10706(var2, 2);

                Text var6;
                try {
                    var6 = class_1983.method_7479(var10);
                } catch (JsonParseException var9) {
                    Throwable var8 = ExceptionUtils.getRootCause(var9);
                    throw new SyntaxException("commands.tellraw.jsonException", var8 == null ? "" : var8.getMessage());
                }

                TitleS2CPacket var7 = new TitleS2CPacket(var4, ChatSerializer.process(var1, var6, var3));
                var3.networkHandler.sendPacket(var7);
                run(var1, this, "commands.title.success");
            }
        } else {
            if (var2.length != 2) {
                throw new IncorrectUsageException("commands.title.usage");
            }

            TitleS2CPacket var5 = new TitleS2CPacket(var4, null);
            var3.networkHandler.sendPacket(var5);
            run(var1, this, "commands.title.success");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
        } else {
            return var2.length == 2 ? method_2894(var2, class_2586.method_10691()) : null;
        }
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

