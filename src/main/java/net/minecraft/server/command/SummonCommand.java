package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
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
        if (var2.length >= 1) {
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
                sendSuccess(var1, "commands.summon.outOfWorld");
            } else {
                NbtCompound var12 = new NbtCompound();
                boolean var13 = false;
                if (var2.length >= 5) {
                    Text var14 = parseText(var1, var2, 4);

                    try {
                        NbtElement var15 = SnbtParser.parse(var14.getString());
                        if (!(var15 instanceof NbtCompound)) {
                            sendSuccess(var1, "commands.summon.tagError", "Not a valid tag");
                            return;
                        }

                        var12 = (NbtCompound)var15;
                        var13 = true;
                    } catch (NbtException var18) {
                        sendSuccess(var1, "commands.summon.tagError", var18.getMessage());
                        return;
                    }
                }

                var12.putString("id", var3);
                Entity var19 = Entities.create(var12, var11);
                if (var19 != null) {
                    var19.setPositionAndAngles(var5, var7, var9, var19.yaw, var19.pitch);
                    if (!var13 && var19 instanceof MobEntity) {
                        ((MobEntity)var19).initialize(null);
                    }

                    var11.addEntity(var19);
                    Entity var20 = var19;

                    for (NbtCompound var16 = var12; var16.contains("Riding", 10); var16 = var16.getCompound("Riding")) {
                        Entity var17 = Entities.create(var16.getCompound("Riding"), var11);
                        if (var17 != null) {
                            var17.setPositionAndAngles(var5, var7, var9, var17.yaw, var17.pitch);
                            var11.addEntity(var17);
                            var20.startRiding(var17);
                        }

                        var20 = var17;
                    }

                    sendSuccess(var1, "commands.summon.success");
                } else {
                    sendSuccess(var1, "commands.summon.failed");
                }
            }
        } else {
            throw new IncorrectUsageException("commands.summon.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, this.getEntityIds()) : null;
    }

    protected String[] getEntityIds() {
        return Entities.getKeys().toArray(new String[0]);
    }
}

