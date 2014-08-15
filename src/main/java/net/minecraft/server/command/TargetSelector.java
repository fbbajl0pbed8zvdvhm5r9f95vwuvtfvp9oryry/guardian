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
            if (!hasTypeArg(var0, var4)) {
                return Collections.emptyList();
            }

            String var5 = var3.group(1);
            BlockPos var6 = parsePos(var4, var0.getCommandSourceBlockPos());
            List var7 = getWorlds(var0, var4);
            ArrayList var8 = Lists.newArrayList();

            for (World var10 : var7) {
                if (var10 != null) {
                    ArrayList var11 = Lists.newArrayList();
                    addTypePredicates(var11, var4, var5);
                    addXpPredicates(var11, var4);
                    addGameModePredicates(var11, var4);
                    addTeamPredicates(var11, var4);
                    addScoreboardPredicates(var11, var4);
                    addNamePredicates(var11, var4);
                    addDistancePredicates(var11, var4, var6);
                    addRotationPredicates(var11, var4);
                    select(var8, var4, var2, var11, var5, var10, var6);
                }
            }

            return filterSelection(var8, var4, var0, var2, var5, var6);
        } else {
            return Collections.emptyList();
        }
    }

    private static List getWorlds(CommandSource var0, Map var1) {
        ArrayList var2 = Lists.newArrayList();
        if (hasPosArg(var1)) {
            var2.add(var0.getCommandSourceWorld());
        } else {
            Collections.addAll(var2, MinecraftServer.getInstance().worlds);
        }

        return var2;
    }

    private static boolean hasTypeArg(CommandSource var0, Map var1) {
        String var2 = getArg(var1, "type");
        var2 = var2 != null && var2.startsWith("!") ? var2.substring(1) : var2;
        if (var2 != null && !Entities.isKey(var2)) {
            TranslatableText var3 = new TranslatableText("commands.generic.entity.invalidType", var2);
            var3.getStyle().setColor(Formatting.RED);
            var0.sendMessage(var3);
            return false;
        } else {
            return true;
        }
    }

    private static void addTypePredicates(List var0, Map var1, String var2) {
        String var3 = getArg(var1, "type");
        boolean var4 = var3 != null && var3.startsWith("!");
        if (var4) {
            var3 = var3.substring(1);
        }

        String var5 = var3;
        boolean var6 = !var2.equals("e");
        boolean var7 = var2.equals("r") && var3 != null;
        if ((var3 == null || !var2.equals("e")) && !var7) {
            if (var6) {
                var0.add(new TargetSelector__83005974());
            }
        } else {
            var0.add(new TargetSelector__42505900(var5, var4));
        }
    }

    private static void addXpPredicates(List var0, Map var1) {
        int var2 = parseInt(var1, "lm", -1);
        int var3 = parseInt(var1, "l", -1);
        if (var2 > -1 || var3 > -1) {
            var0.add(new TargetSelector__20541687(var2, var3));
        }
    }

    private static void addGameModePredicates(List var0, Map var1) {
        int var2 = parseInt(var1, "m", WorldSettings__GameMode.NOT_SET.getId());
        if (var2 != WorldSettings__GameMode.NOT_SET.getId()) {
            var0.add(new TargetSelector__72940618(var2));
        }
    }

    private static void addTeamPredicates(List var0, Map var1) {
        String var2 = getArg(var1, "team");
        boolean var3 = var2 != null && var2.startsWith("!");
        if (var3) {
            var2 = var2.substring(1);
        }

        String var4 = var2;
        if (var2 != null) {
            var0.add(new TargetSelector__85981806(var4, var3));
        }
    }

    private static void addScoreboardPredicates(List var0, Map var1) {
        Map var2 = parseScoreboardScores(var1);
        if (var2 != null && var2.size() > 0) {
            var0.add(new TargetSelector__73882396(var2));
        }
    }

    private static void addNamePredicates(List var0, Map var1) {
        String var2 = getArg(var1, "name");
        boolean var3 = var2 != null && var2.startsWith("!");
        if (var3) {
            var2 = var2.substring(1);
        }

        String var4 = var2;
        if (var2 != null) {
            var0.add(new TargetSelector__03565308(var4, var3));
        }
    }

    private static void addDistancePredicates(List var0, Map var1, BlockPos var2) {
        int var3 = parseInt(var1, "rm", -1);
        int var4 = parseInt(var1, "r", -1);
        if (var2 != null && (var3 >= 0 || var4 >= 0)) {
            int var5 = var3 * var3;
            int var6 = var4 * var4;
            var0.add(new TargetSelector__03332067(var2, var3, var5, var4, var6));
        }
    }

    private static void addRotationPredicates(List var0, Map var1) {
        if (var1.containsKey("rym") || var1.containsKey("ry")) {
            int var2 = wrapDegrees(parseInt(var1, "rym", 0));
            int var3 = wrapDegrees(parseInt(var1, "ry", 359));
            var0.add(new TargetSelector__81168456(var2, var3));
        }

        if (var1.containsKey("rxm") || var1.containsKey("rx")) {
            int var4 = wrapDegrees(parseInt(var1, "rxm", 0));
            int var5 = wrapDegrees(parseInt(var1, "rx", 359));
            var0.add(new TargetSelector__72163334(var4, var5));
        }
    }

    private static void select(List var0, Map var1, Class var2, List var3, String var4, World var5, BlockPos var6) {
        String var7 = getArg(var1, "type");
        var7 = var7 != null && var7.startsWith("!") ? var7.substring(1) : var7;
        boolean var8 = !var4.equals("e");
        boolean var9 = var4.equals("r") && var7 != null;
        int var10 = parseInt(var1, "dx", 0);
        int var11 = parseInt(var1, "dy", 0);
        int var12 = parseInt(var1, "dz", 0);
        int var13 = parseInt(var1, "r", -1);
        Predicate var14 = Predicates.and(var3);
        Predicate var15 = Predicates.and(EntityFilter.ALIVE, var14);
        if (var6 != null) {
            int var16 = var5.players.size();
            int var17 = var5.entities.size();
            boolean var18 = var16 < var17 / 16;
            if (var1.containsKey("dx") || var1.containsKey("dy") || var1.containsKey("dz")) {
                Box var22 = getBox(var6, var10, var11, var12);
                if (var8 && var18 && !var9) {
                    TargetSelector__77021161 var20 = new TargetSelector__77021161(var22);
                    var0.addAll(var5.getPlayers(var2, Predicates.and(var15, var20)));
                } else {
                    var0.addAll(var5.getEntitiesOfType(var2, var22, var15));
                }
            } else if (var13 >= 0) {
                Box var19 = new Box(
                    var6.getX() - var13, var6.getY() - var13, var6.getZ() - var13, var6.getX() + var13 + 1, var6.getY() + var13 + 1, var6.getZ() + var13 + 1
                );
                if (var8 && var18 && !var9) {
                    var0.addAll(var5.getPlayers(var2, var15));
                } else {
                    var0.addAll(var5.getEntitiesOfType(var2, var19, var15));
                }
            } else if (var4.equals("a")) {
                var0.addAll(var5.getPlayers(var2, var14));
            } else if (!var4.equals("p") && (!var4.equals("r") || var9)) {
                var0.addAll(var5.getEntities(var2, var15));
            } else {
                var0.addAll(var5.getPlayers(var2, var15));
            }
        } else if (var4.equals("a")) {
            var0.addAll(var5.getPlayers(var2, var14));
        } else if (!var4.equals("p") && (!var4.equals("r") || var9)) {
            var0.addAll(var5.getEntities(var2, var15));
        } else {
            var0.addAll(var5.getPlayers(var2, var15));
        }
    }

    private static List filterSelection(List var0, Map var1, CommandSource var2, Class var3, String var4, BlockPos var5) {
        int var6 = parseInt(var1, "c", !var4.equals("a") && !var4.equals("e") ? 1 : 0);
        if (!var4.equals("p") && !var4.equals("a") && !var4.equals("e")) {
            if (var4.equals("r")) {
                Collections.shuffle(var0);
            }
        } else if (var5 != null) {
            Collections.sort(var0, new TargetSelector__83391232(var5));
        }

        Entity var7 = var2.asEntity();
        if (var7 != null && var3.isAssignableFrom(var7.getClass()) && var6 == 1 && var0.contains(var7) && !"r".equals(var4)) {
            var0 = Lists.newArrayList(var7);
        }

        if (var6 != 0) {
            if (var6 < 0) {
                Collections.reverse(var0);
            }

            var0 = var0.subList(0, Math.min(Math.abs(var6), var0.size()));
        }

        return var0;
    }

    private static Box getBox(BlockPos var0, int var1, int var2, int var3) {
        boolean var4 = var1 < 0;
        boolean var5 = var2 < 0;
        boolean var6 = var3 < 0;
        int var7 = var0.getX() + (var4 ? var1 : 0);
        int var8 = var0.getY() + (var5 ? var2 : 0);
        int var9 = var0.getZ() + (var6 ? var3 : 0);
        int var10 = var0.getX() + (var4 ? 0 : var1) + 1;
        int var11 = var0.getY() + (var5 ? 0 : var2) + 1;
        int var12 = var0.getZ() + (var6 ? 0 : var3) + 1;
        return new Box(var7, var8, var9, var10, var11, var12);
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

