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
        Entity var4 = var1.asEntity();
        BlockPos var5 = var1.getCommandSourceBlockPos();
        Vec3d var6 = var4 != null ? new Vec3d(var4.x, var4.y, var4.z) : new Vec3d(var5.getX() + 0.5, var5.getY(), var5.getZ() + 0.5);
        double var7 = var6.x;
        double var9 = var6.y;
        double var11 = var6.z;
        if (var2.length >= 4) {
            var7 = parseCoordinate(var7, var2[1], true);
            var9 = parseCoordinate(var9, var2[2], false);
            var11 = parseCoordinate(var11, var2[3], true);
            var5 = new BlockPos(var7, var9, var11);
        }

        World var13 = var1.getCommandSourceWorld();
        if (!var13.isChunkLoaded(var5)) {
            throw new CommandException("commands.summon.outOfWorld");
        }

        if ("LightningBolt".equals(var3)) {
            var13.addGlobalEntity(new LightningBoltEntity(var13, var7, var9, var11));
            sendSuccess(var1, this, "commands.summon.success");
        } else {
            NbtCompound var14 = new NbtCompound();
            boolean var15 = false;
            if (var2.length >= 5) {
                Text var16 = parseText(var1, var2, 4);

                try {
                    var14 = SnbtParser.parse(var16.getString());
                    var15 = true;
                } catch (NbtException var21) {
                    throw new CommandException("commands.summon.tagError", var21.getMessage());
                }
            }

            var14.putString("id", var3);

            Entity var22;
            try {
                var22 = Entities.create(var14, var13);
            } catch (RuntimeException var20) {
                throw new CommandException("commands.summon.failed");
            }

            if (var22 == null) {
                throw new CommandException("commands.summon.failed");
            }

            var22.setPositionAndAngles(var7, var9, var11, var22.yaw, var22.pitch);
            if (!var15 && var22 instanceof MobEntity) {
                ((MobEntity)var22).initialize(var13.getLocalDifficulty(new BlockPos(var22)), null);
            }

            var13.addEntity(var22);
            Entity var17 = var22;

            for (NbtCompound var18 = var14; var17 != null && var18.contains("Riding", 10); var18 = var18.getCompound("Riding")) {
                Entity var19 = Entities.create(var18.getCompound("Riding"), var13);
                if (var19 != null) {
                    var19.setPositionAndAngles(var7, var9, var11, var19.yaw, var19.pitch);
                    var13.addEntity(var19);
                    var17.startRiding(var19);
                }

                var17 = var19;
            }

            sendSuccess(var1, this, "commands.summon.success");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            List var3 = Entities.getKeys();
            var3.add("LightningBolt");
            return suggestMatching(var2, var3);
        } else {
            return null;
        }
    }
}

