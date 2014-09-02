package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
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
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.summon.usage");
        }

        String var3 = var2[0];
        BlockPos var4 = var1.getBlockPos();
        Vec3d var5 = var1.getPos();
        double var6 = var5.x;
        double var8 = var5.y;
        double var10 = var5.z;
        if (var2.length >= 4) {
            var6 = parseDouble(var6, var2[1], true);
            var8 = parseDouble(var8, var2[2], false);
            var10 = parseDouble(var10, var2[3], true);
            var4 = new BlockPos(var6, var8, var10);
        }

        World var12 = var1.getWorld();
        if (!var12.blockExists(var4)) {
            throw new CommandException("commands.summon.outOfWorld");
        }

        if ("LightningBolt".equals(var3)) {
            var12.addEntity(new LightningBoltEntity(var12, var6, var8, var10));
            run(var1, this, "commands.summon.success");
        } else {
            NbtCompound var13 = new NbtCompound();
            boolean var14 = false;
            if (var2.length >= 5) {
                Text var15 = method_4635(var1, var2, 4);

                try {
                    var13 = StringNbtReader.parse(var15.asUnformattedString());
                    var14 = true;
                } catch (NbtException var20) {
                    throw new CommandException("commands.summon.tagError", var20.getMessage());
                }
            }

            var13.putString("id", var3);

            Entity var21;
            try {
                var21 = EntityType.createInstanceFromNbt(var13, var12);
            } catch (RuntimeException var19) {
                throw new CommandException("commands.summon.failed");
            }

            if (var21 == null) {
                throw new CommandException("commands.summon.failed");
            }

            var21.refreshPositionAndAngles(var6, var8, var10, var21.yaw, var21.pitch);
            if (!var14 && var21 instanceof MobEntity) {
                ((MobEntity)var21).initialize(var12.getLocalDifficulty(new BlockPos(var21)), null);
            }

            var12.spawnEntity(var21);
            Entity var16 = var21;

            for (NbtCompound var17 = var13; var16 != null && var17.contains("Riding", 10); var17 = var17.getCompound("Riding")) {
                Entity var18 = EntityType.createInstanceFromNbt(var17.getCompound("Riding"), var12);
                if (var18 != null) {
                    var18.refreshPositionAndAngles(var6, var8, var10, var18.yaw, var18.pitch);
                    var12.spawnEntity(var18);
                    var16.startRiding(var18);
                }

                var16 = var18;
            }

            run(var1, this, "commands.summon.success");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_10708(var2, EntityType.getEntityNames());
        } else {
            return var2.length > 1 && var2.length <= 4 ? method_10707(var2, 1, var3) : null;
        }
    }
}

