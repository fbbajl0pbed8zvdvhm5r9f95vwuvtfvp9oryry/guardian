package net.minecraft.server.command;

import java.util.List;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameRules__Type;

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
    public String getUsage(CommandSource var1) {
        return "commands.gamerule.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        GameRules var3 = this.getGameRules();
        String var4 = var2.length > 0 ? var2[0] : "";
        String var5 = var2.length > 1 ? parseString(var2, 1) : "";
        switch (var2.length) {
            case 0:
                var1.sendMessage(new LiteralText(listArgs(var3.getAll())));
                break;
            case 1:
                if (!var3.contains(var4)) {
                    throw new CommandException("commands.gamerule.norule", var4);
                }

                String var6 = var3.get(var4);
                var1.sendMessage(new LiteralText(var4).append(" = ").append(var6));
                var1.addResult(CommandResults__Type.QUERY_RESULT, var3.getInt(var4));
                break;
            default:
                if (var3.isType(var4, GameRules__Type.BOOLEAN_VALUE) && !"true".equals(var5) && !"false".equals(var5)) {
                    throw new CommandException("commands.generic.boolean.invalid", var5);
                }

                var3.set(var4, var5);
                dispatchEntityEvent(var3, var4);
                sendSuccess(var1, this, "commands.gamerule.success");
        }
    }

    public static void dispatchEntityEvent(GameRules var0, String var1) {
        if ("reducedDebugInfo".equals(var1)) {
            int var2 = var0.getBoolean(var1) ? 22 : 23;

            for (ServerPlayerEntity var4 : MinecraftServer.getInstance().getPlayerManager().getAll()) {
                var4.networkHandler.sendPacket(new EntityEventS2CPacket(var4, (byte)var2));
            }
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, this.getGameRules().getAll());
        }

        if (var2.length == 2) {
            GameRules var4 = this.getGameRules();
            if (var4.isType(var2[0], GameRules__Type.BOOLEAN_VALUE)) {
                return suggestMatching(var2, "true", "false");
            }
        }

        return null;
    }

    private GameRules getGameRules() {
        return MinecraftServer.getInstance().getWorld(0).getGameRules();
    }
}

