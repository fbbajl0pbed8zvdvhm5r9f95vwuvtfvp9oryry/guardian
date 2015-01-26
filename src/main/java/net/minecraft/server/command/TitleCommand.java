package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.title.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.title.usage");
        }

        if (strings.length < 3) {
            if ("title".equals(strings[1]) || "subtitle".equals(strings[1])) {
                throw new IncorrectUsageException("commands.title.usage.title");
            }

            if ("times".equals(strings[1])) {
                throw new IncorrectUsageException("commands.title.usage.times");
            }
        }

        ServerPlayerEntity serverPlayerEntity = parsePlayer(commandSource, strings[0]);
        TitlesS2CPacket.Type type = TitlesS2CPacket.Type.byName(strings[1]);
        if (type != TitlesS2CPacket.Type.CLEAR && type != TitlesS2CPacket.Type.RESET) {
            if (type == TitlesS2CPacket.Type.TIMES) {
                if (strings.length != 5) {
                    throw new IncorrectUsageException("commands.title.usage");
                }

                int i = parseInt(strings[2]);
                int j = parseInt(strings[3]);
                int k = parseInt(strings[4]);
                TitlesS2CPacket titlesS2CPacket2 = new TitlesS2CPacket(i, j, k);
                serverPlayerEntity.networkHandler.sendPacket(titlesS2CPacket2);
                sendSuccess(commandSource, this, "commands.title.success");
            } else {
                if (strings.length < 3) {
                    throw new IncorrectUsageException("commands.title.usage");
                }

                String string = parseString(strings, 2);

                Text text;
                try {
                    text = Text.Serializer.fromJson(string);
                } catch (JsonParseException jsonParseException) {
                    Throwable throwable = ExceptionUtils.getRootCause(jsonParseException);
                    throw new CommandSyntaxException("commands.tellraw.jsonException", throwable == null ? "" : throwable.getMessage());
                }

                TitlesS2CPacket titlesS2CPacket3 = new TitlesS2CPacket(type, TextUtils.updateForEntity(commandSource, text, serverPlayerEntity));
                serverPlayerEntity.networkHandler.sendPacket(titlesS2CPacket3);
                sendSuccess(commandSource, this, "commands.title.success");
            }
        } else {
            if (strings.length != 2) {
                throw new IncorrectUsageException("commands.title.usage");
            }

            TitlesS2CPacket titlesS2CPacket = new TitlesS2CPacket(type, null);
            serverPlayerEntity.networkHandler.sendPacket(titlesS2CPacket);
            sendSuccess(commandSource, this, "commands.title.success");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, MinecraftServer.getInstance().getPlayerNames());
        } else {
            return strings.length == 2 ? suggestMatching(strings, TitlesS2CPacket.Type.getNames()) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

