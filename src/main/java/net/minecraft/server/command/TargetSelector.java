package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.entity.BooleanOperation;
import net.minecraft.entity.ChainedEntityFilter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

public class TargetSelector {
    private static final Pattern TARGET_SELECTOR_PATTERN = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern VALUE_PATTERN = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern ARG_PATTERN = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
    private static final Set POS_ARGS = Sets.newHashSet("x", "y", "z", "rm", "r");

    public static ServerPlayerEntity selectFirstPlayer(CommandSource var0, String var1) {
        return (ServerPlayerEntity)selectFirst(var0, var1, ServerPlayerEntity.class);
    }

    public static Entity selectFirst(CommandSource var0, String var1, Class var2) {
        List var3 = select(var0, var1, var2);
        return var3.size() == 1 ? (Entity)var3.get(0) : null;
    }

    public static Text getSelectionAsText(CommandSource var0, String var1) {
        List var2 = select(var0, var1, Entity.class);
        if (var2.isEmpty()) {
            return null;
        }

        ArrayList var3 = Lists.newArrayList();

        for (Entity var5 : var2) {
            var3.add(var5.getDisplayName());
        }

        return AbstractCommand.listText(var3);
    }

    public static List select(CommandSource var0, String var1, Class var2) {
        Matcher var3 = TARGET_SELECTOR_PATTERN.matcher(var1);
        if (!var3.matches()) {
            return Collections.emptyList();
        }

        Map var4 = parseArgs(var3.group(2));
        String var5 = var3.group(1);
        BlockPos var6 = parsePos(var4, var0.getCommandSourceBlockPos());
        int var7 = parseInt(var4, "rm", 0);
        int var8 = parseInt(var4, "r", 0);
        int var9 = parseInt(var4, "c", !var5.equals("a") && !var5.equals("e") ? 1 : 0);
        int var10 = parseInt(var4, "m", WorldSettings__GameMode.NOT_SET.getId());
        int var11 = parseInt(var4, "lm", -1);
        int var12 = parseInt(var4, "l", -1);
        Map var13 = parseScoreboardScores(var4);
        String var14 = getArg(var4, "type");
        String var15 = getArg(var4, "name");
        String var16 = getArg(var4, "team");
        boolean var17 = var15 != null && var15.startsWith("!");
        boolean var18 = var16 != null && var16.startsWith("!");
        boolean var19 = var14 != null && var14.startsWith("!");
        if (var17) {
            var15 = var15.substring(1);
        }

        if (var18) {
            var16 = var16.substring(1);
        }

        if (var19) {
            var14 = var14.substring(1);
        }

        String var20 = var15;
        String var21 = var16;
        String var22 = var14;
        ArrayList var23 = Lists.newArrayList();
        if (hasPosArg(var4)) {
            var23.add(var0.getCommandSourceWorld());
        } else {
            Collections.addAll(var23, MinecraftServer.getInstance().worlds);
        }

        List var24 = Lists.newArrayList();

        for (World var26 : var23) {
            if (var26 != null) {
                ChainedEntityFilter var27 = new ChainedEntityFilter(BooleanOperation.AND, EntityFilter.ALIVE);
                if (var14 != null && var5.equals("e")) {
                    var27.add(new TargetSelector__42505900(var22, var19));
                } else if (!var5.equals("e")) {
                    var27.add(new TargetSelector__83005974());
                }

                if (var11 > -1 || var12 > -1) {
                    var27.add(new TargetSelector__20541687(var11, var12));
                }

                if (var10 != WorldSettings__GameMode.NOT_SET.getId()) {
                    var27.add(new TargetSelector__72940618(var10));
                }

                if (var16 != null) {
                    var27.add(new TargetSelector__85981806(var21, var18));
                }

                if (var13 != null && var13.size() > 0) {
                    var27.add(new TargetSelector__73882396(var13));
                }

                if (var15 != null) {
                    var27.add(new TargetSelector__03565308(var20, var17));
                }

                if (var6 != null && (var7 > 0 || var8 > 0)) {
                    int var28 = var7 * var7;
                    int var29 = var8 * var8;
                    var27.add(new TargetSelector__03332067(var6, var28, var29));
                }

                if (var6 != null && var8 > 0) {
                    Box var30 = new Box(var6.getX() - var8, var6.getY() - var8, var6.getZ() - var8, var6.getX() + var8, var6.getY() + var8, var6.getZ() + var8);
                    var24.addAll(var26.getEntitiesOfType(var2, var30, var27));
                } else {
                    var24.addAll(var26.getEntities(var2, var27));
                }
            }
        }

        if (!var5.equals("p") && !var5.equals("a")) {
            if (var5.equals("r")) {
                Collections.shuffle(var24);
            }
        } else if (var6 != null) {
            Collections.sort(var24, new TargetSelector__83391232(var6));
        }

        if (var9 != 0) {
            if (var9 < 0) {
                Collections.reverse(var24);
            }

            var24 = var24.subList(0, Math.min(Math.abs(var9), var24.size()));
        }

        return var24;
    }

    private static BlockPos parsePos(Map var0, BlockPos var1) {
        return new BlockPos(parseInt(var0, "x", var1.getX()), parseInt(var0, "y", var1.getY()), parseInt(var0, "z", var1.getZ()));
    }

    private static boolean hasPosArg(Map var0) {
        boolean var1 = false;

        for (String var3 : POS_ARGS) {
            if (var0.containsKey(var3)) {
                var1 = true;
            }
        }

        return var1;
    }

    private static int parseInt(Map var0, String var1, int var2) {
        return var0.containsKey(var1) ? MathHelper.parseInt((String)var0.get(var1), var2) : var2;
    }

    private static String getArg(Map var0, String var1) {
        return (String)var0.get(var1);
    }

    public static Map parseScoreboardScores(Map var0) {
        HashMap var1 = Maps.newHashMap();

        for (String var3 : var0.keySet()) {
            if (var3.startsWith("score_") && var3.length() > "score_".length()) {
                var1.put(var3.substring("score_".length()), MathHelper.parseInt((String)var0.get(var3), 1));
            }
        }

        return var1;
    }

    public static boolean matchesMultiple(String var0) {
        Matcher var1 = TARGET_SELECTOR_PATTERN.matcher(var0);
        if (!var1.matches()) {
            return false;
        }

        Map var2 = parseArgs(var1.group(2));
        String var3 = var1.group(1);
        return parseInt(var2, "c", !var3.equals("a") && !var3.equals("e") ? 1 : 0) != 1;
    }

    public static boolean matchesRawTarget(String var0, String var1) {
        Matcher var2 = TARGET_SELECTOR_PATTERN.matcher(var0);
        return !var2.matches() ? false : var1 == null || var1.equals(var2.group(1));
    }

    public static boolean isValid(String var0) {
        return matchesRawTarget(var0, null);
    }

    private static Map parseArgs(String var0) {
        HashMap var1 = Maps.newHashMap();
        if (var0 == null) {
            return var1;
        }

        int var2 = 0;
        int var3 = -1;

        for (Matcher var4 = VALUE_PATTERN.matcher(var0); var4.find(); var3 = var4.end()) {
            String var5 = null;
            switch (var2++) {
                case 0:
                    var5 = "x";
                    break;
                case 1:
                    var5 = "y";
                    break;
                case 2:
                    var5 = "z";
                    break;
                case 3:
                    var5 = "r";
            }

            if (var5 != null && var4.group(1).length() > 0) {
                var1.put(var5, var4.group(1));
            }
        }

        if (var3 < var0.length()) {
            Matcher var6 = ARG_PATTERN.matcher(var3 == -1 ? var0 : var0.substring(var3));

            while (var6.find()) {
                var1.put(var6.group(1), var6.group(2));
            }
        }

        return var1;
    }
}

