package net.minecraft.server.command;

import java.util.List;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;

public class GameRuleCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "gamerule";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.gamerule.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        GameRules gameRules = this.getGameRules();
        String string = strings.length > 0 ? strings[0] : "";
        String string2 = strings.length > 1 ? parseString(strings, 1) : "";
        switch (strings.length) {
            case 0:
                commandSource.sendMessage(new LiteralText(listArgs(gameRules.getAll())));
                break;
            case 1:
                if (!gameRules.contains(string)) {
                    throw new CommandException("commands.gamerule.norule", string);
                }

                String string3 = gameRules.get(string);
                commandSource.sendMessage(new LiteralText(string).append(" = ").append(string3));
                commandSource.addResult(CommandResults.Type.QUERY_RESULT, gameRules.getInt(string));
                break;
            default:
                if (gameRules.isType(string, GameRules.Type.BOOLEAN_VALUE) && !"true".equals(string2) && !"false".equals(string2)) {
                    throw new CommandException("commands.generic.boolean.invalid", string2);
                }

                gameRules.set(string, string2);
                dispatchEntityEvent(gameRules, string);
                sendSuccess(commandSource, this, "commands.gamerule.success");
        }
    }

    public static void dispatchEntityEvent(GameRules gameRules, String string) {
        if ("reducedDebugInfo".equals(string)) {
            byte b = (byte)(gameRules.getBoolean(string) ? 22 : 23);

            for (ServerPlayerEntity serverPlayerEntity : MinecraftServer.getInstance().getPlayerManager().getAll()) {
                serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, b));
            }
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, this.getGameRules().getAll());
        }

        if (strings.length == 2) {
            GameRules gameRules = this.getGameRules();
            if (gameRules.isType(strings[0], GameRules.Type.BOOLEAN_VALUE)) {
                return suggestMatching(strings, "true", "false");
            }
        }

        return null;
    }

    private GameRules getGameRules() {
        return MinecraftServer.getInstance().getWorld(0).getGameRules();
    }
}

