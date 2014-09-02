package net.minecraft.server.command;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.class_2571;
import net.minecraft.class_2588;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class TeleportCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "tp";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.tp.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.tp.usage");
        }

        byte var3 = 0;
        Entity var4;
        if (var2.length != 2 && var2.length != 4 && var2.length != 6) {
            var4 = getAsPlayer(var1);
        } else {
            var4 = getEntity(var1, var2[0]);
            var3 = 1;
        }

        if (var2.length == 1 || var2.length == 2) {
            Entity var17 = getEntity(var1, var2[var2.length - 1]);
            if (var17.world != var4.world) {
                throw new CommandException("commands.tp.notSameDimension");
            }

            var4.startRiding(null);
            if (var4 instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)var4).networkHandler.requestTeleport(var17.x, var17.y, var17.z, var17.yaw, var17.pitch);
            } else {
                var4.refreshPositionAndAngles(var17.x, var17.y, var17.z, var17.yaw, var17.pitch);
            }

            run(var1, this, "commands.tp.success", var4.getTranslationKey(), var17.getTranslationKey());
        } else {
            if (var2.length < var3 + 3) {
                throw new IncorrectUsageException("commands.tp.usage");
            }

            if (var4.world != null) {
                int var5 = var3;
                class_2588 var6 = method_10700(var4.x, var2[var5++], true);
                class_2588 var7 = method_10699(var4.y, var2[var5++], 0, 0, false);
                class_2588 var8 = method_10700(var4.z, var2[var5++], true);
                class_2588 var9 = method_10700(var4.yaw, var2.length > var5 ? var2[var5++] : "~", false);
                class_2588 var10 = method_10700(var4.pitch, var2.length > var5 ? var2[var5] : "~", false);
                if (var4 instanceof ServerPlayerEntity) {
                    EnumSet var11 = EnumSet.noneOf(class_2571.class);
                    if (var6.method_10717()) {
                        var11.add(class_2571.X);
                    }

                    if (var7.method_10717()) {
                        var11.add(class_2571.Y);
                    }

                    if (var8.method_10717()) {
                        var11.add(class_2571.Z);
                    }

                    if (var10.method_10717()) {
                        var11.add(class_2571.X_ROT);
                    }

                    if (var9.method_10717()) {
                        var11.add(class_2571.Y_ROT);
                    }

                    float var12 = (float)var9.method_10716();
                    if (!var9.method_10717()) {
                        var12 = MathHelper.wrapDegrees(var12);
                    }

                    float var13 = (float)var10.method_10716();
                    if (!var10.method_10717()) {
                        var13 = MathHelper.wrapDegrees(var13);
                    }

                    if (var13 > 90.0F || var13 < -90.0F) {
                        var13 = MathHelper.wrapDegrees(180.0F - var13);
                        var12 = MathHelper.wrapDegrees(var12 + 180.0F);
                    }

                    var4.startRiding(null);
                    ((ServerPlayerEntity)var4)
                        .networkHandler
                        .teleportRequest(var6.method_10716(), var7.method_10716(), var8.method_10716(), var12, var13, var11);
                    var4.setHeadYaw(var12);
                } else {
                    float var18 = (float)MathHelper.wrapDegrees(var9.method_10715());
                    float var19 = (float)MathHelper.wrapDegrees(var10.method_10715());
                    if (var19 > 90.0F || var19 < -90.0F) {
                        var19 = MathHelper.wrapDegrees(180.0F - var19);
                        var18 = MathHelper.wrapDegrees(var18 + 180.0F);
                    }

                    var4.refreshPositionAndAngles(var6.method_10715(), var7.method_10715(), var8.method_10715(), var18, var19);
                    var4.setHeadYaw(var18);
                }

                run(var1, this, "commands.tp.success.coordinates", var4.getTranslationKey(), var6.method_10715(), var7.method_10715(), var8.method_10715());
            }
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length != 1 && var2.length != 2 ? null : method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

