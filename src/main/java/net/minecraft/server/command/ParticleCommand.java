package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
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

        String var30 = var2[0];
        Vec3d var31 = var1.getCommandSourcePos();
        double var32 = (float)parseCoordinate(var31.x, var2[1], true);
        double var9 = (float)parseCoordinate(var31.y, var2[2], true);
        double var11 = (float)parseCoordinate(var31.z, var2[3], true);
        double var13 = (float)parseDouble(var2[4]);
        double var15 = (float)parseDouble(var2[5]);
        double var17 = (float)parseDouble(var2[6]);
        double var19 = (float)parseDouble(var2[7]);
        int var21 = 0;
        if (var2.length > 8) {
            var21 = parseInt(var2[8], 0);
        }

        boolean var22 = false;
        if (var2.length > 9 && "force".equals(var2[9])) {
            var22 = true;
        }

        World var23 = var1.getCommandSourceWorld();
        if (var23 instanceof ServerWorld) {
            ServerWorld var24 = (ServerWorld)var23;
            int[] var25 = new int[var4.getParameterCount()];
            if (var4.hasParameters()) {
                String[] var26 = var2[0].split("_", 3);

                for (int var27 = 1; var27 < var26.length; var27++) {
                    try {
                        var25[var27 - 1] = Integer.parseInt(var26[var27]);
                    } catch (NumberFormatException var29) {
                        throw new CommandException("commands.particle.notFound", var2[0]);
                    }
                }
            }

            var24.addParticle(var4, var22, var32, var9, var11, var21, var13, var15, var17, var19, var25);
            sendSuccess(var1, this, "commands.particle.success", var30, Math.max(var21, 1));
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, ParticleType.getBasicTypes());
        } else if (var2.length > 1 && var2.length <= 4) {
            return suggestCoordinate(var2, 1, var3);
        } else {
            return var2.length == 10 ? suggestMatching(var2, "normal", "force") : null;
        }
    }
}

