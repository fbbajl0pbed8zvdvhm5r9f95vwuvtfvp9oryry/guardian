package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class ParticleCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "particle";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.particle.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 8) {
            throw new IncorrectUsageException("commands.particle.usage");
        }

        boolean var3 = false;
        ParticleType var4 = null;

        for (ParticleType var8 : ParticleType.values()) {
            if (var8.hasParameters()) {
                if (var2[0].startsWith(var8.getKey())) {
                    var3 = true;
                    var4 = var8;
                    break;
                }
            } else if (var2[0].equals(var8.getKey())) {
                var3 = true;
                var4 = var8;
                break;
            }
        }

        if (!var3) {
            throw new CommandException("commands.particle.notFound", var2[0]);
        }

        Entity var36 = var2.length > 10 ? parseEntity(var1, var2[10], Entity.class) : var1.asEntity();
        double var37 = var36 == null ? var1.getCommandSourceBlockPos().getX() + 0.5 : var36.x;
        double var38 = var36 == null ? var1.getCommandSourceBlockPos().getY() + 0.5 : var36.y;
        double var10 = var36 == null ? var1.getCommandSourceBlockPos().getZ() + 0.5 : var36.z;
        String var12 = var2[0];
        double var13 = (float)parseCoordinate(var37, var2[1], true);
        double var15 = (float)parseCoordinate(var38, var2[2], true);
        double var17 = (float)parseCoordinate(var10, var2[3], true);
        double var19 = (float)parseDouble(var2[4]);
        double var21 = (float)parseDouble(var2[5]);
        double var23 = (float)parseDouble(var2[6]);
        double var25 = (float)parseDouble(var2[7]);
        int var27 = 0;
        if (var2.length > 8) {
            var27 = parseInt(var2[8], 0);
        }

        boolean var28 = false;
        if (var2.length > 9 && "force".equals(var2[9])) {
            var28 = true;
        }

        World var29 = var1.getCommandSourceWorld();
        if (var29 instanceof ServerWorld) {
            ServerWorld var30 = (ServerWorld)var29;
            int[] var31 = new int[var4.getParameterCount()];
            if (var4.hasParameters()) {
                String[] var32 = var2[0].split("_", 3);

                for (int var33 = 1; var33 < var32.length; var33++) {
                    try {
                        var31[var33 - 1] = Integer.parseInt(var32[var33]);
                    } catch (NumberFormatException var35) {
                        throw new CommandException("commands.particle.notFound", var2[0]);
                    }
                }
            }

            var30.addParticle(var4, var28, var13, var15, var17, var27, var19, var21, var23, var25, var31);
            sendSuccess(var1, this, "commands.particle.success", var12, Math.max(var27, 1));
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, ParticleType.getBasicTypes());
        } else if (var2.length == 9) {
            return suggestMatching(var2, "normal", "force");
        } else {
            return var2.length == 10 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 10;
    }
}

