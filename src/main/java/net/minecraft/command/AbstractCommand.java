package net.minecraft.command;

import com.google.common.base.Functions;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_2588;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.PlayerSelector;
import net.minecraft.util.math.BlockPos;

public abstract class AbstractCommand implements Command {
    private static CommandProvider commandProvider;

    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public List getAliases() {
        return Collections.emptyList();
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return var1.canUseCommand(this.getPermissionLevel(), this.getCommandName());
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return null;
    }

    public static int parseInt(String var0) {
        try {
            return Integer.parseInt(var0);
        } catch (NumberFormatException var2) {
            throw new InvalidNumberException("commands.generic.num.invalid", var0);
        }
    }

    public static int parseClampedInt(String var0, int var1) {
        return parseClampedInt(var0, var1, Integer.MAX_VALUE);
    }

    public static int parseClampedInt(String var0, int var1, int var2) {
        int var3 = parseInt(var0);
        if (var3 < var1) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", var3, var1);
        } else if (var3 > var2) {
            throw new InvalidNumberException("commands.generic.num.tooBig", var3, var2);
        } else {
            return var3;
        }
    }

    public static long parseLong(String var0) {
        try {
            return Long.parseLong(var0);
        } catch (NumberFormatException var2) {
            throw new InvalidNumberException("commands.generic.num.invalid", var0);
        }
    }

    public static long parseClampedLong(String var0, long var1, long var3) {
        long var5 = parseLong(var0);
        if (var5 < var1) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", var5, var1);
        } else if (var5 > var3) {
            throw new InvalidNumberException("commands.generic.num.tooBig", var5, var3);
        } else {
            return var5;
        }
    }

    public static BlockPos getBlockPos(CommandSource var0, String[] var1, int var2, boolean var3) {
        BlockPos var4 = var0.getBlockPos();
        return new BlockPos(
            parseDouble(var4.getX(), var1[var2], -30000000, 30000000, var3),
            parseDouble(var4.getY(), var1[var2 + 1], 0, 256, false),
            parseDouble(var4.getZ(), var1[var2 + 2], -30000000, 30000000, var3)
        );
    }

    public static double parseDouble(String var0) {
        try {
            double var1 = Double.parseDouble(var0);
            if (!Doubles.isFinite(var1)) {
                throw new InvalidNumberException("commands.generic.num.invalid", var0);
            } else {
                return var1;
            }
        } catch (NumberFormatException var3) {
            throw new InvalidNumberException("commands.generic.num.invalid", var0);
        }
    }

    public static double parseClampedDouble(String var0, double var1) {
        return parseClampedDouble(var0, var1, Double.MAX_VALUE);
    }

    public static double parseClampedDouble(String var0, double var1, double var3) {
        double var5 = parseDouble(var0);
        if (var5 < var1) {
            throw new InvalidNumberException("commands.generic.double.tooSmall", var5, var1);
        } else if (var5 > var3) {
            throw new InvalidNumberException("commands.generic.double.tooBig", var5, var3);
        } else {
            return var5;
        }
    }

    public static boolean parseBoolean(String var0) {
        if (var0.equals("true") || var0.equals("1")) {
            return true;
        } else if (!var0.equals("false") && !var0.equals("0")) {
            throw new CommandException("commands.generic.boolean.invalid", var0);
        } else {
            return false;
        }
    }

    public static ServerPlayerEntity getAsPlayer(CommandSource var0) {
        if (var0 instanceof ServerPlayerEntity) {
            return (ServerPlayerEntity)var0;
        } else {
            throw new PlayerNotFoundException("You must specify which player you wish to perform this action on.");
        }
    }

    public static ServerPlayerEntity getPlayer(CommandSource var0, String var1) {
        ServerPlayerEntity var2 = PlayerSelector.selectPlayer(var0, var1);
        if (var2 == null) {
            try {
                var2 = MinecraftServer.getServer().getPlayerManager().getPlayer(UUID.fromString(var1));
            } catch (IllegalArgumentException var4) {
            }
        }

        if (var2 == null) {
            var2 = MinecraftServer.getServer().getPlayerManager().getPlayer(var1);
        }

        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    public static Entity getEntity(CommandSource var0, String var1) {
        return getEntity(var0, var1, Entity.class);
    }

    public static Entity getEntity(CommandSource var0, String var1, Class var2) {
        Entity var3 = PlayerSelector.selectEntity(var0, var1, var2);
        MinecraftServer var4 = MinecraftServer.getServer();
        if (var3 == null) {
            var3 = var4.getPlayerManager().getPlayer(var1);
        }

        if (var3 == null) {
            try {
                UUID var5 = UUID.fromString(var1);
                var3 = var4.getEntity(var5);
                if (var3 == null) {
                    var3 = var4.getPlayerManager().getPlayer(var5);
                }
            } catch (IllegalArgumentException var6) {
                throw new EntityNotFoundException("commands.generic.entity.invalidUuid");
            }
        }

        if (var3 != null && var2.isAssignableFrom(var3.getClass())) {
            return var3;
        } else {
            throw new EntityNotFoundException();
        }
    }

    public static List getEntities(CommandSource var0, String var1) {
        return PlayerSelector.method_4091(var1) ? PlayerSelector.method_10866(var0, var1, Entity.class) : Lists.newArrayList(getEntity(var0, var1));
    }

    public static String method_5468(CommandSource var0, String var1) {
        try {
            return getPlayer(var0, var1).getTranslationKey();
        } catch (PlayerNotFoundException var3) {
            if (PlayerSelector.method_4091(var1)) {
                throw var3;
            } else {
                return var1;
            }
        }
    }

    public static String method_10714(CommandSource var0, String var1) {
        try {
            return getPlayer(var0, var1).getTranslationKey();
        } catch (PlayerNotFoundException var5) {
            try {
                return getEntity(var0, var1).getUuid().toString();
            } catch (EntityNotFoundException var4) {
                if (PlayerSelector.method_4091(var1)) {
                    throw var4;
                } else {
                    return var1;
                }
            }
        }
    }

    public static Text method_4635(CommandSource var0, String[] var1, int var2) {
        return method_8406(var0, var1, var2, false);
    }

    public static Text method_8406(CommandSource var0, String[] var1, int var2, boolean var3) {
        LiteralText var4 = new LiteralText("");

        for (int var5 = var2; var5 < var1.length; var5++) {
            if (var5 > var2) {
                var4.append(" ");
            }

            Text var6 = new LiteralText(var1[var5]);
            if (var3) {
                Text var7 = PlayerSelector.method_6362(var0, var1[var5]);
                if (var7 == null) {
                    if (PlayerSelector.method_4091(var1[var5])) {
                        throw new PlayerNotFoundException();
                    }
                } else {
                    var6 = var7;
                }
            }

            var4.append(var6);
        }

        return var4;
    }

    public static String method_10706(String[] var0, int var1) {
        StringBuilder var2 = new StringBuilder();

        for (int var3 = var1; var3 < var0.length; var3++) {
            if (var3 > var1) {
                var2.append(" ");
            }

            String var4 = var0[var3];
            var2.append(var4);
        }

        return var2.toString();
    }

    public static class_2588 method_10700(double var0, String var2, boolean var3) {
        return method_10699(var0, var2, -30000000, 30000000, var3);
    }

    public static class_2588 method_10699(double var0, String var2, int var3, int var4, boolean var5) {
        boolean var6 = var2.startsWith("~");
        if (var6 && Double.isNaN(var0)) {
            throw new InvalidNumberException("commands.generic.num.invalid", var0);
        }

        double var7 = 0.0;
        if (!var6 || var2.length() > 1) {
            boolean var9 = var2.contains(".");
            if (var6) {
                var2 = var2.substring(1);
            }

            var7 += parseDouble(var2);
            if (!var9 && !var6 && var5) {
                var7 += 0.5;
            }
        }

        if (var3 != 0 || var4 != 0) {
            if (var7 < var3) {
                throw new InvalidNumberException("commands.generic.double.tooSmall", var7, var3);
            }

            if (var7 > var4) {
                throw new InvalidNumberException("commands.generic.double.tooBig", var7, var4);
            }
        }

        return new class_2588(var7 + (var6 ? var0 : 0.0), var7, var6);
    }

    public static double parseDouble(double var0, String var2, boolean var3) {
        return parseDouble(var0, var2, -30000000, 30000000, var3);
    }

    public static double parseDouble(double var0, String var2, int var3, int var4, boolean var5) {
        boolean var6 = var2.startsWith("~");
        if (var6 && Double.isNaN(var0)) {
            throw new InvalidNumberException("commands.generic.num.invalid", var0);
        }

        double var7 = var6 ? var0 : 0.0;
        if (!var6 || var2.length() > 1) {
            boolean var9 = var2.contains(".");
            if (var6) {
                var2 = var2.substring(1);
            }

            var7 += parseDouble(var2);
            if (!var9 && !var6 && var5) {
                var7 += 0.5;
            }
        }

        if (var3 != 0 || var4 != 0) {
            if (var7 < var3) {
                throw new InvalidNumberException("commands.generic.double.tooSmall", var7, var3);
            }

            if (var7 > var4) {
                throw new InvalidNumberException("commands.generic.double.tooBig", var7, var4);
            }
        }

        return var7;
    }

    public static Item getItem(CommandSource var0, String var1) {
        Identifier var2 = new Identifier(var1);
        Item var3 = (Item)Item.REGISTRY.get(var2);
        if (var3 == null) {
            throw new InvalidNumberException("commands.give.item.notFound", var2);
        } else {
            return var3;
        }
    }

    public static Block getBlock(CommandSource var0, String var1) {
        Identifier var2 = new Identifier(var1);
        if (!Block.REGISTRY.containsKey(var2)) {
            throw new InvalidNumberException("commands.give.block.notFound", var2);
        } else {
            Block var3 = (Block)Block.REGISTRY.get(var2);
            if (var3 == null) {
                throw new InvalidNumberException("commands.give.block.notFound", var2);
            } else {
                return var3;
            }
        }
    }

    public static String concat(Object[] var0) {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < var0.length; var2++) {
            String var3 = var0[var2].toString();
            if (var2 > 0) {
                if (var2 == var0.length - 1) {
                    var1.append(" and ");
                } else {
                    var1.append(", ");
                }
            }

            var1.append(var3);
        }

        return var1.toString();
    }

    public static Text concat(List var0) {
        LiteralText var1 = new LiteralText("");

        for (int var2 = 0; var2 < var0.size(); var2++) {
            if (var2 > 0) {
                if (var2 == var0.size() - 1) {
                    var1.append(" and ");
                } else if (var2 > 0) {
                    var1.append(", ");
                }
            }

            var1.append((Text)var0.get(var2));
        }

        return var1;
    }

    public static String concat(Collection var0) {
        return concat(var0.toArray(new String[var0.size()]));
    }

    public static List method_10707(String[] var0, int var1, BlockPos var2) {
        if (var2 == null) {
            return null;
        }

        int var4 = var0.length - 1;
        String var3;
        if (var4 == var1) {
            var3 = Integer.toString(var2.getX());
        } else if (var4 == var1 + 1) {
            var3 = Integer.toString(var2.getY());
        } else {
            if (var4 != var1 + 2) {
                return null;
            }

            var3 = Integer.toString(var2.getZ());
        }

        return Lists.newArrayList(var3);
    }

    public static List method_10712(String[] var0, int var1, BlockPos var2) {
        if (var2 == null) {
            return null;
        }

        int var4 = var0.length - 1;
        String var3;
        if (var4 == var1) {
            var3 = Integer.toString(var2.getX());
        } else {
            if (var4 != var1 + 1) {
                return null;
            }

            var3 = Integer.toString(var2.getZ());
        }

        return Lists.newArrayList(var3);
    }

    public static boolean method_2883(String var0, String var1) {
        return var1.regionMatches(true, 0, var0, 0, var0.length());
    }

    public static List method_2894(String[] var0, String... var1) {
        return method_10708(var0, Arrays.asList(var1));
    }

    public static List method_10708(String[] var0, Collection var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = Lists.newArrayList();
        if (!var1.isEmpty()) {
            for (String var5 : Iterables.transform(var1, Functions.toStringFunction())) {
                if (method_2883(var2, var5)) {
                    var3.add(var5);
                }
            }

            if (var3.isEmpty()) {
                for (Object var7 : var1) {
                    if (var7 instanceof Identifier && method_2883(var2, ((Identifier)var7).getPath())) {
                        var3.add(String.valueOf(var7));
                    }
                }
            }
        }

        return var3;
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return false;
    }

    public static void run(CommandSource var0, Command var1, String var2, Object... var3) {
        run(var0, var1, 0, var2, var3);
    }

    public static void run(CommandSource var0, Command var1, int var2, String var3, Object... var4) {
        if (commandProvider != null) {
            commandProvider.run(var0, var1, var2, var3, var4);
        }
    }

    public static void setCommandProvider(CommandProvider var0) {
        commandProvider = var0;
    }

    public int compareTo(Command var1) {
        return this.getCommandName().compareTo(var1.getCommandName());
    }
}

