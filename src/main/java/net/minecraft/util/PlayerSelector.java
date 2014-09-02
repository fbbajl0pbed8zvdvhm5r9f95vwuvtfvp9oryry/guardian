package net.minecraft.util;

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
import net.minecraft.class_4549;
import net.minecraft.class_4557;
import net.minecraft.class_4560;
import net.minecraft.class_4573;
import net.minecraft.class_4586;
import net.minecraft.class_4595;
import net.minecraft.class_4596;
import net.minecraft.class_4599;
import net.minecraft.class_4601;
import net.minecraft.class_4608;
import net.minecraft.class_4613;
import net.minecraft.class_4616;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class PlayerSelector {
    private static final Pattern field_4946 = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern field_4947 = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern field_4948 = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
    private static final Set positionsPattern = Sets.newHashSet("x", "y", "z", "dx", "dy", "dz", "rm", "r");

    public static ServerPlayerEntity selectPlayer(CommandSource var0, String var1) {
        return (ServerPlayerEntity)selectEntity(var0, var1, ServerPlayerEntity.class);
    }

    public static Entity selectEntity(CommandSource var0, String var1, Class var2) {
        List var3 = method_10866(var0, var1, var2);
        return var3.size() == 1 ? (Entity)var3.get(0) : null;
    }

    public static Text method_6362(CommandSource var0, String var1) {
        List var2 = method_10866(var0, var1, Entity.class);
        if (var2.isEmpty()) {
            return null;
        }

        ArrayList var3 = Lists.newArrayList();

        for (Entity var5 : var2) {
            var3.add(var5.getName());
        }

        return AbstractCommand.concat(var3);
    }

    public static List method_10866(CommandSource var0, String var1, Class var2) {
        Matcher var3 = field_4946.matcher(var1);
        if (var3.matches() && var0.canUseCommand(1, "@")) {
            Map var4 = method_4098(var3.group(2));
            if (!method_10867(var0, var4)) {
                return Collections.emptyList();
            }

            String var5 = var3.group(1);
            BlockPos var6 = method_10864(var4, var0.getBlockPos());
            List var7 = method_10862(var0, var4);
            ArrayList var8 = Lists.newArrayList();

            for (World var10 : var7) {
                if (var10 != null) {
                    ArrayList var11 = Lists.newArrayList();
                    var11.addAll(method_10859(var4, var5));
                    var11.addAll(method_10863(var4));
                    var11.addAll(method_10868(var4));
                    var11.addAll(method_10869(var4));
                    var11.addAll(method_10870(var4));
                    var11.addAll(method_10871(var4));
                    var11.addAll(method_10857(var4, var6));
                    var11.addAll(method_10872(var4));
                    var8.addAll(method_10858(var4, var2, var11, var5, var10, var6));
                }
            }

            return method_10856(var8, var4, var0, var2, var5, var6);
        } else {
            return Collections.emptyList();
        }
    }

    private static List method_10862(CommandSource var0, Map var1) {
        ArrayList var2 = Lists.newArrayList();
        if (method_10873(var1)) {
            var2.add(var0.getWorld());
        } else {
            Collections.addAll(var2, MinecraftServer.getServer().worlds);
        }

        return var2;
    }

    private static boolean method_10867(CommandSource var0, Map var1) {
        String var2 = method_10865(var1, "type");
        var2 = var2 != null && var2.startsWith("!") ? var2.substring(1) : var2;
        if (var2 != null && !EntityType.isEntityRegistered(var2)) {
            TranslatableText var3 = new TranslatableText("commands.generic.entity.invalidType", var2);
            var3.getStyle().setFormatting(Formatting.RED);
            var0.sendMessage(var3);
            return false;
        } else {
            return true;
        }
    }

    private static List method_10859(Map var0, String var1) {
        ArrayList var2 = Lists.newArrayList();
        String var3 = method_10865(var0, "type");
        boolean var4 = var3 != null && var3.startsWith("!");
        if (var4) {
            var3 = var3.substring(1);
        }

        String var5 = var3;
        boolean var6 = !var1.equals("e");
        boolean var7 = var1.equals("r") && var3 != null;
        if ((var3 == null || !var1.equals("e")) && !var7) {
            if (var6) {
                var2.add(new class_4586());
            }
        } else {
            var2.add(new class_4549(var5, var4));
        }

        return var2;
    }

    private static List method_10863(Map var0) {
        ArrayList var1 = Lists.newArrayList();
        int var2 = method_10860(var0, "lm", -1);
        int var3 = method_10860(var0, "l", -1);
        if (var2 > -1 || var3 > -1) {
            var1.add(new class_4595(var2, var3));
        }

        return var1;
    }

    private static List method_10868(Map var0) {
        ArrayList var1 = Lists.newArrayList();
        int var2 = method_10860(var0, "m", GameMode.NOT_SET.getGameModeId());
        if (var2 != GameMode.NOT_SET.getGameModeId()) {
            var1.add(new class_4596(var2));
        }

        return var1;
    }

    private static List method_10869(Map var0) {
        ArrayList var1 = Lists.newArrayList();
        String var2 = method_10865(var0, "team");
        boolean var3 = var2 != null && var2.startsWith("!");
        if (var3) {
            var2 = var2.substring(1);
        }

        String var4 = var2;
        if (var2 != null) {
            var1.add(new class_4599(var4, var3));
        }

        return var1;
    }

    private static List method_10870(Map var0) {
        ArrayList var1 = Lists.newArrayList();
        Map var2 = method_4728(var0);
        if (var2 != null && var2.size() > 0) {
            var1.add(new class_4601(var2));
        }

        return var1;
    }

    private static List method_10871(Map var0) {
        ArrayList var1 = Lists.newArrayList();
        String var2 = method_10865(var0, "name");
        boolean var3 = var2 != null && var2.startsWith("!");
        if (var3) {
            var2 = var2.substring(1);
        }

        String var4 = var2;
        if (var2 != null) {
            var1.add(new class_4608(var4, var3));
        }

        return var1;
    }

    private static List method_10857(Map var0, BlockPos var1) {
        ArrayList var2 = Lists.newArrayList();
        int var3 = method_10860(var0, "rm", -1);
        int var4 = method_10860(var0, "r", -1);
        if (var1 != null && (var3 >= 0 || var4 >= 0)) {
            int var5 = var3 * var3;
            int var6 = var4 * var4;
            var2.add(new class_4613(var1, var3, var5, var4, var6));
        }

        return var2;
    }

    private static List method_10872(Map var0) {
        ArrayList var1 = Lists.newArrayList();
        if (var0.containsKey("rym") || var0.containsKey("ry")) {
            int var2 = method_10854(method_10860(var0, "rym", 0));
            int var3 = method_10854(method_10860(var0, "ry", 359));
            var1.add(new class_4616(var2, var3));
        }

        if (var0.containsKey("rxm") || var0.containsKey("rx")) {
            int var4 = method_10854(method_10860(var0, "rxm", 0));
            int var5 = method_10854(method_10860(var0, "rx", 359));
            var1.add(new class_4557(var4, var5));
        }

        return var1;
    }

    private static List method_10858(Map var0, Class var1, List var2, String var3, World var4, BlockPos var5) {
        ArrayList var6 = Lists.newArrayList();
        String var7 = method_10865(var0, "type");
        var7 = var7 != null && var7.startsWith("!") ? var7.substring(1) : var7;
        boolean var8 = !var3.equals("e");
        boolean var9 = var3.equals("r") && var7 != null;
        int var10 = method_10860(var0, "dx", 0);
        int var11 = method_10860(var0, "dy", 0);
        int var12 = method_10860(var0, "dz", 0);
        int var13 = method_10860(var0, "r", -1);
        Predicate var14 = Predicates.and(var2);
        Predicate var15 = Predicates.and(EntityPredicate.VALID_ENTITY, var14);
        if (var5 != null) {
            int var16 = var4.playerEntities.size();
            int var17 = var4.loadedEntities.size();
            boolean var18 = var16 < var17 / 16;
            if (var0.containsKey("dx") || var0.containsKey("dy") || var0.containsKey("dz")) {
                Box var22 = method_10855(var5, var10, var11, var12);
                if (var8 && var18 && !var9) {
                    class_4560 var20 = new class_4560(var22);
                    var6.addAll(var4.method_8536(var1, Predicates.and(var15, var20)));
                } else {
                    var6.addAll(var4.getEntitiesInBox(var1, var22, var15));
                }
            } else if (var13 >= 0) {
                Box var19 = new Box(
                    var5.getX() - var13, var5.getY() - var13, var5.getZ() - var13, var5.getX() + var13 + 1, var5.getY() + var13 + 1, var5.getZ() + var13 + 1
                );
                if (var8 && var18 && !var9) {
                    var6.addAll(var4.method_8536(var1, var15));
                } else {
                    var6.addAll(var4.getEntitiesInBox(var1, var19, var15));
                }
            } else if (var3.equals("a")) {
                var6.addAll(var4.method_8536(var1, var14));
            } else if (!var3.equals("p") && (!var3.equals("r") || var9)) {
                var6.addAll(var4.method_8514(var1, var15));
            } else {
                var6.addAll(var4.method_8536(var1, var15));
            }
        } else if (var3.equals("a")) {
            var6.addAll(var4.method_8536(var1, var14));
        } else if (!var3.equals("p") && (!var3.equals("r") || var9)) {
            var6.addAll(var4.method_8514(var1, var15));
        } else {
            var6.addAll(var4.method_8536(var1, var15));
        }

        return var6;
    }

    private static List method_10856(List var0, Map var1, CommandSource var2, Class var3, String var4, BlockPos var5) {
        int var6 = method_10860(var1, "c", !var4.equals("a") && !var4.equals("e") ? 1 : 0);
        if (!var4.equals("p") && !var4.equals("a") && !var4.equals("e")) {
            if (var4.equals("r")) {
                Collections.shuffle(var0);
            }
        } else if (var5 != null) {
            Collections.sort(var0, new class_4573(var5));
        }

        Entity var7 = var2.getEntity();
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

    private static Box method_10855(BlockPos var0, int var1, int var2, int var3) {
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

    public static int method_10854(int var0) {
        var0 %= 360;
        if (var0 >= 160) {
            var0 -= 360;
        }

        if (var0 < 0) {
            var0 += 360;
        }

        return var0;
    }

    private static BlockPos method_10864(Map var0, BlockPos var1) {
        return new BlockPos(method_10860(var0, "x", var1.getX()), method_10860(var0, "y", var1.getY()), method_10860(var0, "z", var1.getZ()));
    }

    private static boolean method_10873(Map var0) {
        for (String var2 : positionsPattern) {
            if (var0.containsKey(var2)) {
                return true;
            }
        }

        return false;
    }

    private static int method_10860(Map var0, String var1, int var2) {
        return var0.containsKey(var1) ? MathHelper.parseInt((String)var0.get(var1), var2) : var2;
    }

    private static String method_10865(Map var0, String var1) {
        return (String)var0.get(var1);
    }

    public static Map method_4728(Map var0) {
        HashMap var1 = Maps.newHashMap();

        for (String var3 : var0.keySet()) {
            if (var3.startsWith("score_") && var3.length() > "score_".length()) {
                var1.put(var3.substring("score_".length()), MathHelper.parseInt((String)var0.get(var3), 1));
            }
        }

        return var1;
    }

    public static boolean method_4088(String var0) {
        Matcher var1 = field_4946.matcher(var0);
        if (!var1.matches()) {
            return false;
        }

        Map var2 = method_4098(var1.group(2));
        String var3 = var1.group(1);
        int var4 = !"a".equals(var3) && !"e".equals(var3) ? 1 : 0;
        return method_10860(var2, "c", var4) != 1;
    }

    public static boolean method_4091(String var0) {
        return field_4946.matcher(var0).matches();
    }

    private static Map method_4098(String var0) {
        HashMap var1 = Maps.newHashMap();
        if (var0 == null) {
            return var1;
        }

        int var2 = 0;
        int var3 = -1;

        for (Matcher var4 = field_4947.matcher(var0); var4.find(); var3 = var4.end()) {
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
            Matcher var6 = field_4948.matcher(var3 == -1 ? var0 : var0.substring(var3));

            while (var6.find()) {
                var1.put(var6.group(1), var6.group(2));
            }
        }

        return var1;
    }
}

