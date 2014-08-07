package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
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

        String var32 = var2[0];
        Entity var33 = var1.asEntity();
        BlockPos var34 = var1.getCommandSourceBlockPos();
        Vec3d var35 = var33 != null ? new Vec3d(var33.x, var33.y, var33.z) : new Vec3d(var34.getX() + 0.5, var34.getY() + 0.5, var34.getZ() + 0.5);
        double var9 = (float)parseCoordinate(var35.x, var2[1], true);
        double var11 = (float)parseCoordinate(var35.y, var2[2], true);
        double var13 = (float)parseCoordinate(var35.z, var2[3], true);
        double var15 = (float)parseDouble(var2[4]);
        double var17 = (float)parseDouble(var2[5]);
        double var19 = (float)parseDouble(var2[6]);
        double var21 = (float)parseDouble(var2[7]);
        int var23 = 0;
        if (var2.length > 8) {
            var23 = parseInt(var2[8], 0);
        }

        boolean var24 = false;
        if (var2.length > 9 && "force".equals(var2[9])) {
            var24 = true;
        }

        World var25 = var1.getCommandSourceWorld();
        if (var25 instanceof ServerWorld) {
            ServerWorld var26 = (ServerWorld)var25;
            int[] var27 = new int[var4.getParameterCount()];
            if (var4.hasParameters()) {
                String[] var28 = var2[0].split("_", 3);

                for (int var29 = 1; var29 < var28.length; var29++) {
                    try {
                        var27[var29 - 1] = Integer.parseInt(var28[var29]);
                    } catch (NumberFormatException var31) {
                        throw new CommandException("commands.particle.notFound", var2[0]);
                    }
                }
            }

            var26.addParticle(var4, var24, var9, var11, var13, var23, var15, var17, var19, var21, var27);
            sendSuccess(var1, this, "commands.particle.success", var32, Math.max(var23, 1));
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

