package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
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
        "happyVillager"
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

        for (String var7 : BASIC_TYPES) {
            if (var2[0].equals(var7)) {
                var3 = true;
                break;
            }
        }

        if (!var3) {
            for (String var34 : COMPLEX_TYPES) {
                if (var2[0].startsWith(var34)) {
                    var3 = true;
                    break;
                }
            }
        }

        if (!var3) {
            throw new IncorrectUsageException("commands.particle.notFound", var2[0]);
        }

        double var30 = var1.getCommandSourceBlockPos().getX() + 0.5;
        double var33 = var1.getCommandSourceBlockPos().getY() + 0.5;
        double var8 = var1.getCommandSourceBlockPos().getZ() + 0.5;
        Entity var10 = var1.asEntity();
        if (var10 != null) {
            var30 = var10.x;
            var33 = var10.y;
            var8 = var10.z;
        }

        if (var2.length > 9) {
            LivingEntity var11 = (LivingEntity)parseEntity(var1, var2[9], LivingEntity.class);
            if (var11 != null) {
                var30 = var11.x;
                var33 = var11.y;
                var8 = var11.z;
            }
        }

        String var35 = var2[0];
        double var12 = (float)parseCoordinate(var30, var2[1], true);
        double var14 = (float)parseCoordinate(var33, var2[2], true);
        double var16 = (float)parseCoordinate(var8, var2[3], true);
        double var18 = (float)parseDouble(var2[4]);
        double var20 = (float)parseDouble(var2[5]);
        double var22 = (float)parseDouble(var2[6]);
        double var24 = (float)parseDouble(var2[7]);
        int var26 = 0;
        if (var2.length > 8) {
            var26 = parseInt(var2[8], 0);
        }

        World var27 = var1.getCommandSourceWorld();
        if (var27 instanceof ServerWorld) {
            ServerWorld var28 = (ServerWorld)var27;
            var28.addParticle(var35, var12, var14, var16, var26, var18, var20, var22, var24);
            sendSuccess(var1, this, "commands.particle.success", var35, Math.max(var26, 1));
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

