package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class SummonCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "summon";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.summon.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1) {
            String var3 = var2[0];
            double var4 = var1.getPosition().x + 0.5;
            double var6 = var1.getPosition().y;
            double var8 = var1.getPosition().z + 0.5;
            if (var2.length >= 4) {
                var4 = method_6332(var1, var4, var2[1]);
                var6 = method_6332(var1, var6, var2[2]);
                var8 = method_6332(var1, var8, var2[3]);
            }

            World var10 = var1.getWorld();
            if (!var10.isPosLoaded((int)var4, (int)var6, (int)var8)) {
                method_2890(var1, "commands.summon.outOfWorld");
            } else {
                NbtCompound var11 = new NbtCompound();
                boolean var12 = false;
                if (var2.length >= 5) {
                    Text var13 = method_4635(var1, var2, 4);

                    try {
                        NbtElement var14 = StringNbtReader.method_7377(var13.asUnformattedString());
                        if (!(var14 instanceof NbtCompound)) {
                            method_2890(var1, "commands.summon.tagError", "Not a valid tag");
                            return;
                        }

                        var11 = (NbtCompound)var14;
                        var12 = true;
                    } catch (NbtException var17) {
                        method_2890(var1, "commands.summon.tagError", var17.getMessage());
                        return;
                    }
                }

                var11.putString("id", var3);
                Entity var18 = EntityType.createInstanceFromNbt(var11, var10);
                if (var18 != null) {
                    var18.refreshPositionAndAngles(var4, var6, var8, var18.yaw, var18.pitch);
                    if (!var12 && var18 instanceof MobEntity) {
                        ((MobEntity)var18).method_6156(null);
                    }

                    var10.spawnEntity(var18);
                    Entity var19 = var18;

                    for (NbtCompound var15 = var11; var15.contains("Riding", 10); var15 = var15.getCompound("Riding")) {
                        Entity var16 = EntityType.createInstanceFromNbt(var15.getCompound("Riding"), var10);
                        if (var16 != null) {
                            var16.refreshPositionAndAngles(var4, var6, var8, var16.yaw, var16.pitch);
                            var10.spawnEntity(var16);
                            var19.startRiding(var16);
                        }

                        var19 = var16;
                    }

                    method_2890(var1, "commands.summon.success");
                } else {
                    method_2890(var1, "commands.summon.failed");
                }
            }
        } else {
            throw new IncorrectUsageException("commands.summon.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2894(var2, this.method_7144()) : null;
    }

    protected String[] method_7144() {
        return EntityType.method_8367().toArray(new String[0]);
    }
}

