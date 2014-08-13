package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SummonCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "summon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.summon.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.summon.usage");
        }

        String var3 = var2[0];
        BlockPos var4 = var1.getCommandSourceBlockPos();
        Vec3d var5 = var1.getCommandSourcePos();
        double var6 = var5.x;
        double var8 = var5.y;
        double var10 = var5.z;
        if (var2.length >= 4) {
            var6 = parseCoordinate(var6, var2[1], true);
            var8 = parseCoordinate(var8, var2[2], false);
            var10 = parseCoordinate(var10, var2[3], true);
            var4 = new BlockPos(var6, var8, var10);
        }

        World var12 = var1.getCommandSourceWorld();
        if (!var12.isChunkLoaded(var4)) {
            throw new CommandException("commands.summon.outOfWorld");
        }

        if ("LightningBolt".equals(var3)) {
            var12.addGlobalEntity(new LightningBoltEntity(var12, var6, var8, var10));
            sendSuccess(var1, this, "commands.summon.success");
        } else {
            NbtCompound var13 = new NbtCompound();
            boolean var14 = false;
            if (var2.length >= 5) {
                Text var15 = parseText(var1, var2, 4);

                try {
                    var13 = SnbtParser.parse(var15.getString());
                    var14 = true;
                } catch (NbtException var20) {
                    throw new CommandException("commands.summon.tagError", var20.getMessage());
                }
            }

            var13.putString("id", var3);

            Entity var21;
            try {
                var21 = Entities.create(var13, var12);
            } catch (RuntimeException var19) {
                throw new CommandException("commands.summon.failed");
            }

            if (var21 == null) {
                throw new CommandException("commands.summon.failed");
            }

            var21.setPositionAndAngles(var6, var8, var10, var21.yaw, var21.pitch);
            if (!var14 && var21 instanceof MobEntity) {
                ((MobEntity)var21).initialize(var12.getLocalDifficulty(new BlockPos(var21)), null);
            }

            var12.addEntity(var21);
            Entity var16 = var21;

            for (NbtCompound var17 = var13; var16 != null && var17.contains("Riding", 10); var17 = var17.getCompound("Riding")) {
                Entity var18 = Entities.create(var17.getCompound("Riding"), var12);
                if (var18 != null) {
                    var18.setPositionAndAngles(var6, var8, var10, var18.yaw, var18.pitch);
                    var12.addEntity(var18);
                    var16.startRiding(var18);
                }

                var16 = var18;
            }

            sendSuccess(var1, this, "commands.summon.success");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, Entities.getKeys());
        } else {
            return var2.length > 1 && var2.length <= 4 ? suggestCoordinate(var2, 1, var3) : null;
        }
    }
}

