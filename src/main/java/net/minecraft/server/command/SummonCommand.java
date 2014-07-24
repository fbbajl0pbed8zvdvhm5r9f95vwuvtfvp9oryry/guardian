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
        double var5 = var4.getX() + 0.5;
        double var7 = var4.getY();
        double var9 = var4.getZ() + 0.5;
        if (var2.length >= 4) {
            var5 = parseCoordinate(var5, var2[1], true);
            var7 = parseCoordinate(var7, var2[2], false);
            var9 = parseCoordinate(var9, var2[3], true);
            var4 = new BlockPos(var5, var7, var9);
        }

        World var11 = var1.getCommandSourceWorld();
        if (!var11.isChunkLoaded(var4)) {
            throw new CommandException("commands.summon.outOfWorld");
        }

        if ("LightningBolt".equals(var3)) {
            var11.addGlobalEntity(new LightningBoltEntity(var11, var5, var7, var9));
            sendSuccess(var1, this, "commands.summon.success");
        } else {
            NbtCompound var12 = new NbtCompound();
            boolean var13 = false;
            if (var2.length >= 5) {
                Text var14 = parseText(var1, var2, 4);

                try {
                    var12 = SnbtParser.parse(var14.getString());
                    var13 = true;
                } catch (NbtException var19) {
                    throw new CommandException("commands.summon.tagError", var19.getMessage());
                }
            }

            var12.putString("id", var3);

            Entity var20;
            try {
                var20 = Entities.create(var12, var11);
            } catch (RuntimeException var18) {
                throw new CommandException("commands.summon.failed");
            }

            if (var20 == null) {
                throw new CommandException("commands.summon.failed");
            }

            var20.setPositionAndAngles(var5, var7, var9, var20.yaw, var20.pitch);
            if (!var13 && var20 instanceof MobEntity) {
                ((MobEntity)var20).initialize(var11.getLocalDifficulty(new BlockPos(var20)), null);
            }

            var11.addEntity(var20);
            Entity var15 = var20;

            for (NbtCompound var16 = var12; var15 != null && var16.contains("Riding", 10); var16 = var16.getCompound("Riding")) {
                Entity var17 = Entities.create(var16.getCompound("Riding"), var11);
                if (var17 != null) {
                    var17.setPositionAndAngles(var5, var7, var9, var17.yaw, var17.pitch);
                    var11.addEntity(var17);
                    var15.startRiding(var17);
                }

                var15 = var17;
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

