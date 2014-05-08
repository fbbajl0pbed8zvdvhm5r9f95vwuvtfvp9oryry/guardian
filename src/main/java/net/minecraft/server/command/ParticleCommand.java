package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public class ParticleCommand extends AbstractCommand {
    private static final String[] BASIC_TYPES = new String[]{
        "hugeexplosion",
        "largeexplode",
        "fireworksSpark",
        "bubble",
        "suspended",
        "depthsuspend",
        "townaura",
        "crit",
        "magicCrit",
        "smoke",
        "mobSpell",
        "mobSpellAmbient",
        "spell",
        "instantSpell",
        "witchMagic",
        "note",
        "portal",
        "enchantmenttable",
        "explode",
        "flame",
        "lava",
        "footstep",
        "splash",
        "wake",
        "largesmoke",
        "cloud",
        "reddust",
        "snowballpoof",
        "dripWater",
        "dripLava",
        "snowshovel",
        "slime",
        "heart",
        "angryVillager",
        "happyVillager",
        "barrier"
    };
    private static final String[] COMPLEX_TYPES = new String[]{"iconcrack_", "blockcrack_", "blockdust_"};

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
            throw new IncorrectUsageException("commands.particle.notFound", var2[0]);
        }

        double var35 = var1.getCommandSourceBlockPos().getX() + 0.5;
        double var36 = var1.getCommandSourceBlockPos().getY() + 0.5;
        double var9 = var1.getCommandSourceBlockPos().getZ() + 0.5;
        Entity var11 = var1.asEntity();
        if (var11 != null) {
            var35 = var11.x;
            var36 = var11.y;
            var9 = var11.z;
        }

        if (var2.length > 9) {
            LivingEntity var12 = (LivingEntity)parseEntity(var1, var2[9], LivingEntity.class);
            var35 = var12.x;
            var36 = var12.y;
            var9 = var12.z;
        }

        String var37 = var2[0];
        double var13 = (float)parseCoordinate(var35, var2[1], true);
        double var15 = (float)parseCoordinate(var36, var2[2], true);
        double var17 = (float)parseCoordinate(var9, var2[3], true);
        double var19 = (float)parseDouble(var2[4]);
        double var21 = (float)parseDouble(var2[5]);
        double var23 = (float)parseDouble(var2[6]);
        double var25 = (float)parseDouble(var2[7]);
        int var27 = 0;
        if (var2.length > 8) {
            var27 = parseInt(var2[8], 0);
        }

        World var28 = var1.getCommandSourceWorld();
        if (var28 instanceof ServerWorld) {
            ServerWorld var29 = (ServerWorld)var28;
            int[] var30 = new int[var4.getParameterCount()];
            if (var4.hasParameters()) {
                String[] var31 = var2[0].split("_", 3);

                for (int var32 = 1; var32 < var31.length; var32++) {
                    try {
                        var30[var32 - 1] = Integer.parseInt(var31[var32]);
                    } catch (NumberFormatException var34) {
                        throw new IncorrectUsageException("commands.particle.notFound", var2[0]);
                    }
                }
            }

            var29.addParticle(var4, var13, var15, var17, var27, var19, var21, var23, var25, var30);
            sendSuccess(var1, this, "commands.particle.success", var37, Math.max(var27, 1));
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 9) {
            return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
        } else {
            return var2.length == 1 ? suggestMatching(var2, BASIC_TYPES) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 9;
    }
}

