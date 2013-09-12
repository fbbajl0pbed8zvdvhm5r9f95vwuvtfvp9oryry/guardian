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
            double var4 = var1.getCommandSourceBlockPos().x + 0.5;
            double var6 = var1.getCommandSourceBlockPos().y;
            double var8 = var1.getCommandSourceBlockPos().z + 0.5;
            if (var2.length >= 4) {
                var4 = parseCoordinate(var1, var4, var2[1]);
                var6 = parseCoordinate(var1, var6, var2[2]);
                var8 = parseCoordinate(var1, var8, var2[3]);
            }

            World var10 = var1.getCommandSourceWorld();
            if (!var10.isChunkLoaded((int)var4, (int)var6, (int)var8)) {
                sendSuccess(var1, "commands.summon.outOfWorld");
            } else {
                NbtCompound var11 = new NbtCompound();
                boolean var12 = false;
                if (var2.length >= 5) {
                    Text var13 = parseText(var1, var2, 4);

                    try {
                        NbtElement var14 = SnbtParser.parse(var13.getString());
                        if (!(var14 instanceof NbtCompound)) {
                            sendSuccess(var1, "commands.summon.tagError", "Not a valid tag");
                            return;
                        }

                        var11 = (NbtCompound)var14;
                        var12 = true;
                    } catch (NbtException var17) {
                        sendSuccess(var1, "commands.summon.tagError", var17.getMessage());
                        return;
                    }
                }

                var11.putString("id", var3);
                Entity var18 = Entities.create(var11, var10);
                if (var18 != null) {
                    var18.setPositionAndAngles(var4, var6, var8, var18.yaw, var18.pitch);
                    if (!var12 && var18 instanceof MobEntity) {
                        ((MobEntity)var18).initialize(null);
                    }

                    var10.addEntity(var18);
                    Entity var19 = var18;

                    for (NbtCompound var15 = var11; var15.contains("Riding", 10); var15 = var15.getCompound("Riding")) {
                        Entity var16 = Entities.create(var15.getCompound("Riding"), var10);
                        if (var16 != null) {
                            var16.setPositionAndAngles(var4, var6, var8, var16.yaw, var16.pitch);
                            var10.addEntity(var16);
                            var19.startRiding(var16);
                        }

                        var19 = var16;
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

