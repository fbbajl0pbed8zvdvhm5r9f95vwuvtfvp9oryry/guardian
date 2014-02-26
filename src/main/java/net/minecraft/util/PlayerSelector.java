package net.minecraft.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class PlayerSelector {
    private static final Pattern field_4946 = Pattern.compile("^@([parf])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern field_4947 = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern field_4948 = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");

    public static ServerPlayerEntity selectPlayer(CommandSource var0, String var1) {
        ServerPlayerEntity[] var2 = selectPlayers(var0, var1);
        return var2 != null && var2.length == 1 ? var2[0] : null;
    }

    public static Text method_6362(CommandSource var0, String var1) {
        ServerPlayerEntity[] var2 = selectPlayers(var0, var1);
        if (var2 != null && var2.length != 0) {
            Text[] var3 = new Text[var2.length];

            for (int var4 = 0; var4 < var3.length; var4++) {
                var3[var4] = var2[var4].getName();
            }

            return AbstractCommand.method_8407(var3);
        } else {
            return null;
        }
    }

    public static ServerPlayerEntity[] selectPlayers(CommandSource var0, String var1) {
        Matcher var2 = field_4946.matcher(var1);
        if (var2.matches()) {
            Map var3 = method_4098(var2.group(2));
            String var4 = var2.group(1);
            int var5 = method_4093(var4);
            int var6 = method_4094(var4);
            int var7 = method_4096(var4);
            int var8 = method_4095(var4);
            int var9 = method_4097(var4);
            int var10 = GameMode.NOT_SET.getGameModeId();
            BlockPos var11 = var0.getPosition();
            Map var12 = method_4728(var3);
            String var13 = null;
            String var14 = null;
            boolean var15 = false;
            if (var3.containsKey("rm")) {
                var5 = MathHelper.parseInt((String)var3.get("rm"), var5);
                var15 = true;
            }

            if (var3.containsKey("r")) {
                var6 = MathHelper.parseInt((String)var3.get("r"), var6);
                var15 = true;
            }

            if (var3.containsKey("lm")) {
                var7 = MathHelper.parseInt((String)var3.get("lm"), var7);
            }

            if (var3.containsKey("l")) {
                var8 = MathHelper.parseInt((String)var3.get("l"), var8);
            }

            if (var3.containsKey("x")) {
                var11.x = MathHelper.parseInt((String)var3.get("x"), var11.x);
                var15 = true;
            }

            if (var3.containsKey("y")) {
                var11.y = MathHelper.parseInt((String)var3.get("y"), var11.y);
                var15 = true;
            }

            if (var3.containsKey("z")) {
                var11.z = MathHelper.parseInt((String)var3.get("z"), var11.z);
                var15 = true;
            }

            if (var3.containsKey("m")) {
                var10 = MathHelper.parseInt((String)var3.get("m"), var10);
            }

            if (var3.containsKey("c")) {
                var9 = MathHelper.parseInt((String)var3.get("c"), var9);
            }

            if (var3.containsKey("team")) {
                var14 = (String)var3.get("team");
            }

            if (var3.containsKey("name")) {
                var13 = (String)var3.get("name");
            }

            World var16 = var15 ? var0.getWorld() : null;
            if (var4.equals("p") || var4.equals("a")) {
                List var19 = MinecraftServer.getServer().getPlayerManager().method_5296(var11, var5, var6, var9, var10, var7, var8, var12, var13, var14, var16);
                return var19.isEmpty() ? new ServerPlayerEntity[0] : var19.toArray(new ServerPlayerEntity[var19.size()]);
            } else if (var4.equals("r")) {
                List var17 = MinecraftServer.getServer().getPlayerManager().method_5296(var11, var5, var6, 0, var10, var7, var8, var12, var13, var14, var16);
                Collections.shuffle(var17);
                var17 = var17.subList(0, Math.min(var9, var17.size()));
                return var17.isEmpty() ? new ServerPlayerEntity[0] : var17.toArray(new ServerPlayerEntity[var17.size()]);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Map method_4728(Map var0) {
        HashMap var1 = new HashMap();

        for (String var3 : var0.keySet()) {
            if (var3.startsWith("score_") && var3.length() > "score_".length()) {
                String var4 = var3.substring("score_".length());
                var1.put(var4, MathHelper.parseInt((String)var0.get(var3), 1));
            }
        }

        return var1;
    }

    public static boolean method_4088(String var0) {
        Matcher var1 = field_4946.matcher(var0);
        if (var1.matches()) {
            Map var2 = method_4098(var1.group(2));
            String var3 = var1.group(1);
            int var4 = method_4097(var3);
            if (var2.containsKey("c")) {
                var4 = MathHelper.parseInt((String)var2.get("c"), var4);
            }

            return var4 != 1;
        } else {
            return false;
        }
    }

    public static boolean method_4089(String var0, String var1) {
        Matcher var2 = field_4946.matcher(var0);
        if (var2.matches()) {
            String var3 = var2.group(1);
            return var1 == null || var1.equals(var3);
        } else {
            return false;
        }
    }

    public static boolean method_4091(String var0) {
        return method_4089(var0, null);
    }

    private static final int method_4093(String var0) {
        return 0;
    }

    private static final int method_4094(String var0) {
        return 0;
    }

    private static final int method_4095(String var0) {
        return Integer.MAX_VALUE;
    }

    private static final int method_4096(String var0) {
        return 0;
    }

    private static final int method_4097(String var0) {
        return var0.equals("a") ? 0 : 1;
    }

    private static Map method_4098(String var0) {
        HashMap var1 = new HashMap();
        if (var0 == null) {
            return var1;
        }

        Matcher var2 = field_4947.matcher(var0);
        int var3 = 0;

        int var4;
        for (var4 = -1; var2.find(); var4 = var2.end()) {
            String var5 = null;
            switch (var3++) {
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

            if (var5 != null && var2.group(1).length() > 0) {
                var1.put(var5, var2.group(1));
            }
        }

        if (var4 < var0.length()) {
            var2 = field_4948.matcher(var4 == -1 ? var0 : var0.substring(var4));

            while (var2.find()) {
                var1.put(var2.group(1), var2.group(2));
            }
        }

        return var1;
    }
}

