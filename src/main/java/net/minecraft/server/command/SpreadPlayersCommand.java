package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SpreadPlayersCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "spreadplayers";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.spreadplayers.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 6) {
            throw new IncorrectUsageException("commands.spreadplayers.usage");
        }

        int var3 = 0;
        BlockPos var4 = var1.getCommandSourceBlockPos();
        double var5 = parseCoordinate(var4.getX(), var2[var3++], true);
        double var7 = parseCoordinate(var4.getZ(), var2[var3++], true);
        double var9 = parseDouble(var2[var3++], 0.0);
        double var11 = parseDouble(var2[var3++], var9 + 1.0);
        boolean var13 = parseBoolean(var2[var3++]);
        ArrayList var14 = Lists.newArrayList();

        while (var3 < var2.length) {
            String var15 = var2[var3++];
            if (TargetSelector.isValid(var15)) {
                List var16 = TargetSelector.select(var1, var15, Entity.class);
                if (var16.size() == 0) {
                    throw new EntityNotFoundException();
                }

                var14.addAll(var16);
            } else {
                ServerPlayerEntity var22 = MinecraftServer.getInstance().getPlayerManager().get(var15);
                if (var22 == null) {
                    throw new PlayerNotFoundException();
                }

                var14.add(var22);
            }
        }

        var1.addResult(CommandResults__Type.AFFECTED_ENTITIES, var14.size());
        if (var14.isEmpty()) {
            throw new EntityNotFoundException();
        }

        var1.sendMessage(new TranslatableText("commands.spreadplayers.spreading." + (var13 ? "teams" : "players"), var14.size(), var11, var5, var7, var9));
        this.spreadPlayers(var1, var14, new SpreadPlayersCommand__Pile(var5, var7), var9, var11, ((Entity)var14.get(0)).world, var13);
    }

    private void spreadPlayers(CommandSource var1, List var2, SpreadPlayersCommand__Pile var3, double var4, double var6, World var8, boolean var9) {
        Random var10 = new Random();
        double var11 = var3.x - var6;
        double var13 = var3.z - var6;
        double var15 = var3.x + var6;
        double var17 = var3.z + var6;
        SpreadPlayersCommand__Pile[] var19 = this.makePiles(var10, var9 ? this.getTeamCount(var2) : var2.size(), var11, var13, var15, var17);
        int var20 = this.spreadPlayers(var3, var4, var8, var10, var11, var13, var15, var17, var19, var9);
        double var21 = this.teleportPlayers(var2, var8, var19, var9);
        sendSuccess(var1, this, "commands.spreadplayers.success." + (var9 ? "teams" : "players"), var19.length, var3.x, var3.z);
        if (var19.length > 1) {
            var1.sendMessage(new TranslatableText("commands.spreadplayers.info." + (var9 ? "teams" : "players"), String.format("%.2f", var21), var20));
        }
    }

    private int getTeamCount(List var1) {
        HashSet var2 = Sets.newHashSet();

        for (Entity var4 : var1) {
            if (var4 instanceof PlayerEntity) {
                var2.add(((PlayerEntity)var4).getScoreboardTeam());
            } else {
                var2.add(null);
            }
        }

        return var2.size();
    }

    private int spreadPlayers(
        SpreadPlayersCommand__Pile var1,
        double var2,
        World var4,
        Random var5,
        double var6,
        double var8,
        double var10,
        double var12,
        SpreadPlayersCommand__Pile[] var14,
        boolean var15
    ) {
        boolean var16 = true;
        double var18 = Float.MAX_VALUE;

        int var17;
        for (var17 = 0; var17 < 10000 && var16; var17++) {
            var16 = false;
            var18 = Float.MAX_VALUE;

            for (int var20 = 0; var20 < var14.length; var20++) {
                SpreadPlayersCommand__Pile var21 = var14[var20];
                int var22 = 0;
                SpreadPlayersCommand__Pile var23 = new SpreadPlayersCommand__Pile();

                for (int var24 = 0; var24 < var14.length; var24++) {
                    if (var20 != var24) {
                        SpreadPlayersCommand__Pile var25 = var14[var24];
                        double var26 = var21.distanceTo(var25);
                        var18 = Math.min(var26, var18);
                        if (var26 < var2) {
                            var22++;
                            var23.x = var23.x + (var25.x - var21.x);
                            var23.z = var23.z + (var25.z - var21.z);
                        }
                    }
                }

                if (var22 > 0) {
                    var23.x /= var22;
                    var23.z /= var22;
                    double var32 = var23.absolute();
                    if (var32 > 0.0) {
                        var23.normalize();
                        var21.subtract(var23);
                    } else {
                        var21.setPileLocation(var5, var6, var8, var10, var12);
                    }

                    var16 = true;
                }

                if (var21.clamp(var6, var8, var10, var12)) {
                    var16 = true;
                }
            }

            if (!var16) {
                for (SpreadPlayersCommand__Pile var31 : var14) {
                    if (!var31.isNotFireOrLiquidAtTopOfWorld(var4)) {
                        var31.setPileLocation(var5, var6, var8, var10, var12);
                        var16 = true;
                    }
                }
            }
        }

        if (var17 >= 10000) {
            throw new CommandException(
                "commands.spreadplayers.failure." + (var15 ? "teams" : "players"), var14.length, var1.x, var1.z, String.format("%.2f", var18)
            );
        } else {
            return var17;
        }
    }

    private double teleportPlayers(List var1, World var2, SpreadPlayersCommand__Pile[] var3, boolean var4) {
        double var5 = 0.0;
        int var7 = 0;
        HashMap var8 = Maps.newHashMap();

        for (int var9 = 0; var9 < var1.size(); var9++) {
            Entity var10 = (Entity)var1.get(var9);
            SpreadPlayersCommand__Pile var11;
            if (var4) {
                AbstractTeam var12 = var10 instanceof PlayerEntity ? ((PlayerEntity)var10).getScoreboardTeam() : null;
                if (!var8.containsKey(var12)) {
                    var8.put(var12, var3[var7++]);
                }

                var11 = (SpreadPlayersCommand__Pile)var8.get(var12);
            } else {
                var11 = var3[var7++];
            }

            var10.teleport(MathHelper.floor(var11.x) + 0.5F, var11.getAboveHighestNonAir(var2), MathHelper.floor(var11.z) + 0.5);
            double var17 = Double.MAX_VALUE;

            for (int var14 = 0; var14 < var3.length; var14++) {
                if (var11 != var3[var14]) {
                    double var15 = var11.distanceTo(var3[var14]);
                    var17 = Math.min(var15, var17);
                }
            }

            var5 += var17;
        }

        return var5 / var1.size();
    }

    private SpreadPlayersCommand__Pile[] makePiles(Random var1, int var2, double var3, double var5, double var7, double var9) {
        SpreadPlayersCommand__Pile[] var11 = new SpreadPlayersCommand__Pile[var2];

        for (int var12 = 0; var12 < var11.length; var12++) {
            SpreadPlayersCommand__Pile var13 = new SpreadPlayersCommand__Pile();
            var13.setPileLocation(var1, var3, var5, var7, var9);
            var11[var12] = var13;
        }

        return var11;
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 && var2.length <= 2 ? suggestHorizontalCoordinate(var2, 0, var3) : null;
    }
}

