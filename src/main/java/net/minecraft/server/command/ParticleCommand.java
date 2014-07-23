package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.particle.ParticleType;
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

        String var29 = var2[0];
        double var30 = (float)parseCoordinate(var1.getCommandSourceBlockPos().getX() + 0.5, var2[1], true);
        double var31 = (float)parseCoordinate(var1.getCommandSourceBlockPos().getY() + 0.5, var2[2], true);
        double var10 = (float)parseCoordinate(var1.getCommandSourceBlockPos().getZ() + 0.5, var2[3], true);
        double var12 = (float)parseDouble(var2[4]);
        double var14 = (float)parseDouble(var2[5]);
        double var16 = (float)parseDouble(var2[6]);
        double var18 = (float)parseDouble(var2[7]);
        int var20 = 0;
        if (var2.length > 8) {
            var20 = parseInt(var2[8], 0);
        }

        boolean var21 = false;
        if (var2.length > 9 && "force".equals(var2[9])) {
            var21 = true;
        }

        World var22 = var1.getCommandSourceWorld();
        if (var22 instanceof ServerWorld) {
            ServerWorld var23 = (ServerWorld)var22;
            int[] var24 = new int[var4.getParameterCount()];
            if (var4.hasParameters()) {
                String[] var25 = var2[0].split("_", 3);

                for (int var26 = 1; var26 < var25.length; var26++) {
                    try {
                        var24[var26 - 1] = Integer.parseInt(var25[var26]);
                    } catch (NumberFormatException var28) {
                        throw new CommandException("commands.particle.notFound", var2[0]);
                    }
                }
            }

            var23.addParticle(var4, var21, var30, var31, var10, var20, var12, var14, var16, var18, var24);
            sendSuccess(var1, this, "commands.particle.success", var29, Math.max(var20, 1));
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return suggestMatching(var2, ParticleType.getBasicTypes());
        } else {
            return var2.length == 9 ? suggestMatching(var2, "normal", "force") : null;
        }
    }
}

