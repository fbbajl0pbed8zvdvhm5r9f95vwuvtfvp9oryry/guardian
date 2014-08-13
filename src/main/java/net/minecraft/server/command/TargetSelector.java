package net.minecraft.server.command;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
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
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;

public class TargetSelector {
    private static final Pattern TARGET_SELECTOR_PATTERN = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern VALUE_PATTERN = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern ARG_PATTERN = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
    private static final Set POS_ARGS = Sets.newHashSet("x", "y", "z", "dx", "dy", "dz", "rm", "r");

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
        if (var3.matches() && var0.canUseCommand(1, "@")) {
            Map var4 = parseArgs(var3.group(2));
            String var5 = var3.group(1);
            BlockPos var6 = parsePos(var4, var0.getCommandSourceBlockPos());
            int var7 = parseInt(var4, "rm", -1);
            int var8 = parseInt(var4, "r", -1);
            int var9 = parseInt(var4, "dx", -1);
            int var10 = parseInt(var4, "dy", -1);
            int var11 = parseInt(var4, "dz", -1);
            int var12 = parseInt(var4, "c", !var5.equals("a") && !var5.equals("e") ? 1 : 0);
            int var13 = parseInt(var4, "m", WorldSettings__GameMode.NOT_SET.getId());
            int var14 = parseInt(var4, "lm", -1);
            int var15 = parseInt(var4, "l", -1);
            Map var16 = parseScoreboardScores(var4);
            String var17 = getArg(var4, "type");
            String var18 = getArg(var4, "name");
            String var19 = getArg(var4, "team");
            boolean var20 = var18 != null && var18.startsWith("!");
            boolean var21 = var19 != null && var19.startsWith("!");
            boolean var22 = var17 != null && var17.startsWith("!");
            if (var20) {
                var18 = var18.substring(1);
            }

            if (var21) {
                var19 = var19.substring(1);
            }

            if (var22) {
                var17 = var17.substring(1);
            }

            String var23 = var18;
            String var24 = var19;
            String var25 = var17;
            if (var17 != null && !Entities.isKey(var25)) {
                TranslatableText var40 = new TranslatableText("commands.generic.entity.invalidType", var25);
                var40.getStyle().setColor(Formatting.RED);
                var0.sendMessage(var40);
                return Collections.emptyList();
            }

            ArrayList var26 = Lists.newArrayList();
            if (hasPosArg(var4)) {
                var26.add(var0.getCommandSourceWorld());
            } else {
                Collections.addAll(var26, MinecraftServer.getInstance().worlds);
            }

            List var27 = Lists.newArrayList();

            for (World var29 : var26) {
                if (var29 != null) {
                    ArrayList var30 = Lists.newArrayList();
                    boolean var31 = !var5.equals("e");
                    boolean var32 = var5.equals("r") && var17 != null;
                    if ((var17 == null || !var5.equals("e")) && !var32) {
                        if (var31) {
                            var30.add(new TargetSelector__83005974());
                        }
                    } else {
                        var30.add(new TargetSelector__42505900(var25, var22));
                    }

                    if (var14 > -1 || var15 > -1) {
                        var30.add(new TargetSelector__20541687(var14, var15));
                    }

                    if (var13 != WorldSettings__GameMode.NOT_SET.getId()) {
                        var30.add(new TargetSelector__72940618(var13));
                    }

                    if (var19 != null) {
                        var30.add(new TargetSelector__85981806(var24, var21));
                    }

                    if (var16 != null && var16.size() > 0) {
                        var30.add(new TargetSelector__73882396(var16));
                    }

                    if (var18 != null) {
                        var30.add(new TargetSelector__03565308(var23, var20));
                    }

                    if (var6 != null && (var7 >= 0 || var8 >= 0)) {
                        int var33 = var7 * var7;
                        int var34 = var8 * var8;
                        var30.add(new TargetSelector__03332067(var6, var7, var33, var8, var34));
                    }

                    if (var4.containsKey("rym") || var4.containsKey("ry")) {
                        int var42 = wrapDegrees(parseInt(var4, "rym", 0));
                        int var45 = wrapDegrees(parseInt(var4, "ry", 359));
                        var30.add(new TargetSelector__81168456(var42, var45));
                    }

                    if (var4.containsKey("rxm") || var4.containsKey("rx")) {
                        int var43 = wrapDegrees(parseInt(var4, "rxm", 0));
                        int var46 = wrapDegrees(parseInt(var4, "rx", 359));
                        var30.add(new TargetSelector__72163334(var43, var46));
                    }

                    Predicate var44 = Predicates.and(var30);
                    Predicate var47 = Predicates.and(EntityFilter.ALIVE, var44);
                    if (var6 != null) {
                        int var35 = var29.players.size();
                        int var36 = var29.entities.size();
                        boolean var37 = var35 < var36 / 16;
                        if (var9 >= 0 || var10 >= 0 || var11 >= 0) {
                            Box var48 = new Box(var6.getX(), var6.getY(), var6.getZ(), var6.getX() + var9 + 1, var6.getY() + var10 + 1, var6.getZ() + var11 + 1);
                            if (var31 && var37 && !var32) {
                                TargetSelector__77021161 var39 = new TargetSelector__77021161(var48);
                                var27.addAll(var29.getPlayers(var2, Predicates.and(var47, var39)));
                            } else {
                                var27.addAll(var29.getEntitiesOfType(var2, var48, var47));
                            }
                        } else if (var8 >= 0) {
                            Box var38 = new Box(
                                var6.getX() - var8,
                                var6.getY() - var8,
                                var6.getZ() - var8,
                                var6.getX() + var8 + 1,
                                var6.getY() + var8 + 1,
                                var6.getZ() + var8 + 1
                            );
                            if (var31 && var37 && !var32) {
                                var27.addAll(var29.getPlayers(var2, var47));
                            } else {
                                var27.addAll(var29.getEntitiesOfType(var2, var38, var47));
                            }
                        } else if (var5.equals("a")) {
                            var27.addAll(var29.getPlayers(var2, var44));
                        } else if (!var5.equals("p") && (!var5.equals("r") || var32)) {
                            var27.addAll(var29.getEntities(var2, var47));
                        } else {
                            var27.addAll(var29.getPlayers(var2, var47));
                        }
                    } else if (var5.equals("a")) {
                        var27.addAll(var29.getPlayers(var2, var44));
                    } else if (!var5.equals("p") && (!var5.equals("r") || var32)) {
                        var27.addAll(var29.getEntities(var2, var47));
                    } else {
                        var27.addAll(var29.getPlayers(var2, var47));
                    }
                }
            }

            if (!var5.equals("p") && !var5.equals("a") && !var5.equals("e")) {
                if (var5.equals("r")) {
                    Collections.shuffle(var27);
                }
            } else if (var6 != null) {
                Collections.sort(var27, new TargetSelector__83391232(var6));
            }

            Entity var41 = var0.asEntity();
            if (var41 != null && var2.isAssignableFrom(var41.getClass()) && var12 == 1 && var27.contains(var41) && !"r".equals(var5)) {
                var27 = Lists.newArrayList(var41);
            }

            if (var12 != 0) {
                if (var12 < 0) {
                    Collections.reverse(var27);
                }

                var27 = var27.subList(0, Math.min(Math.abs(var12), var27.size()));
            }

            return var27;
        } else {
            return Collections.emptyList();
        }
    }

    public static int wrapDegrees(int var0) {
        var0 %= 360;
        if (var0 >= 160) {
            var0 -= 360;
        }

        if (var0 < 0) {
            var0 += 360;
        }

        return var0;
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
        return var2.matches() && (var1 == null || var1.equals(var2.group(1)));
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

