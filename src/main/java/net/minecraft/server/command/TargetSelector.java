package net.minecraft.server.command;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.WorldSettings__GameMode;

public class TargetSelector {
    private static final Pattern TARGET_SELECTOR_PATTERN = Pattern.compile("^@([parf])(?:\\[([\\w=,-]*)\\])?$");
    private static final Pattern VALUE_PATTERN = Pattern.compile("\\G(-?\\w*)(?:$|,)");
    private static final Pattern ARG_PATTERN = Pattern.compile("\\G(\\w)=(-?\\w+)(?:$|,)");

    public static ServerPlayerEntity selectFirstPlayer(CommandSource var0, String var1) {
        ServerPlayerEntity[] var2 = select(var0, var1);
        return var2 != null && var2.length == 1 ? var2[0] : null;
    }

    public static String getSelectionAsText(CommandSource var0, String var1) {
        ServerPlayerEntity[] var2 = select(var0, var1);
        if (var2 != null && var2.length != 0) {
            String[] var3 = new String[var2.length];

            for (int var4 = 0; var4 < var3.length; var4++) {
                var3[var4] = var2[var4].getName();
            }

            return AbstractCommand.listArgs(var3);
        } else {
            return null;
        }
    }

    public static ServerPlayerEntity[] select(CommandSource var0, String var1) {
        Matcher var2 = TARGET_SELECTOR_PATTERN.matcher(var1);
        if (!var2.matches()) {
            return null;
        }

        Map var3 = parseArgs(var2.group(2));
        String var4 = var2.group(1);
        int var5 = getMinRotation(var4);
        int var6 = getTargetCount(var4);
        int var7 = WorldSettings__GameMode.NOT_SET.getId();
        Vec3i var8 = var0.getCommandSourceBlockPos();
        if (var3.containsKey("r")) {
            var5 = MathHelper.parseInt((String)var3.get("r"), var5);
        }

        if (var3.containsKey("x")) {
            var8.x = MathHelper.parseInt((String)var3.get("x"), var8.x);
        }

        if (var3.containsKey("y")) {
            var8.y = MathHelper.parseInt((String)var3.get("y"), var8.y);
        }

        if (var3.containsKey("z")) {
            var8.z = MathHelper.parseInt((String)var3.get("z"), var8.z);
        }

        if (var3.containsKey("m")) {
            var7 = MathHelper.parseInt((String)var3.get("m"), var7);
        }

        if (var3.containsKey("c")) {
            var6 = MathHelper.parseInt((String)var3.get("c"), var6);
        }

        if (var4.equals("p") || var4.equals("a")) {
            List var11 = MinecraftServer.getInstance().getPlayerManager().getMatching(var8, var5, var6, var7);
            return var11 != null && !var11.isEmpty() ? var11.toArray(new ServerPlayerEntity[0]) : new ServerPlayerEntity[0];
        }

        if (!var4.equals("r")) {
            return null;
        }

        List var9 = MinecraftServer.getInstance().getPlayerManager().getMatching(var8, var5, 0, var7);
        Collections.shuffle(var9);
        var9 = var9.subList(0, Math.min(var6, var9.size()));
        return var9 != null && !var9.isEmpty() ? var9.toArray(new ServerPlayerEntity[0]) : new ServerPlayerEntity[0];
    }

    public static boolean matchesMultiple(String var0) {
        Matcher var1 = TARGET_SELECTOR_PATTERN.matcher(var0);
        if (var1.matches()) {
            Map var2 = parseArgs(var1.group(2));
            String var3 = var1.group(1);
            int var4 = getTargetCount(var3);
            if (var2.containsKey("c")) {
                var4 = MathHelper.parseInt((String)var2.get("c"), var4);
            }

            return var4 != 1;
        } else {
            return false;
        }
    }

    public static boolean matchesRawTarget(String var0, String var1) {
        Matcher var2 = TARGET_SELECTOR_PATTERN.matcher(var0);
        if (!var2.matches()) {
            return false;
        }

        String var3 = var2.group(1);
        return var1 == null || var1.equals(var3);
    }

    public static boolean isValid(String var0) {
        return matchesRawTarget(var0, null);
    }

    private static final int getMinRotation(String var0) {
        return 0;
    }

    private static final int getTargetCount(String var0) {
        return var0.equals("a") ? 0 : 1;
    }

    private static Map parseArgs(String var0) {
        HashMap var1 = new HashMap();
        if (var0 == null) {
            return var1;
        }

        Matcher var2 = VALUE_PATTERN.matcher(var0);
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
            var2 = ARG_PATTERN.matcher(var4 == -1 ? var0 : var0.substring(var4));

            while (var2.find()) {
                var1.put(var2.group(1), var2.group(2));
            }
        }

        return var1;
    }
}

