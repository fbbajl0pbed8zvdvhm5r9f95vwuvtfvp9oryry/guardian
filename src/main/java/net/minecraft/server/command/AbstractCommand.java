package net.minecraft.server.command;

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
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.handler.CommandListener;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public abstract class AbstractCommand implements Command {
    private static CommandListener listener;

    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public List getAliases() {
        return Collections.emptyList();
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return var1.canUseCommand(this.getRequiredPermissionLevel(), this.getName());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return null;
    }

    public static int parseInt(String var0) {
        try {
            return Integer.parseInt(var0);
        } catch (NumberFormatException var2) {
            throw new InvalidNumberException("commands.generic.num.invalid", var0);
        }
    }

    public static int parseInt(String var0, int var1) {
        return parseInt(var0, var1, Integer.MAX_VALUE);
    }

    public static int parseInt(String var0, int var1, int var2) {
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

    public static long parseLong(String var0, long var1, long var3) {
        long var5 = parseLong(var0);
        if (var5 < var1) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", var5, var1);
        } else if (var5 > var3) {
            throw new InvalidNumberException("commands.generic.num.tooBig", var5, var3);
        } else {
            return var5;
        }
    }

    public static BlockPos parseBlockPos(CommandSource var0, String[] var1, int var2, boolean var3) {
        BlockPos var4 = var0.getCommandSourceBlockPos();
        return new BlockPos(
            parseCoordinate(var4.getX(), var1[var2], -30000000, 30000000, var3),
            parseCoordinate(var4.getY(), var1[var2 + 1], 0, 256, false),
            parseCoordinate(var4.getZ(), var1[var2 + 2], -30000000, 30000000, var3)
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

    public static double parseDouble(String var0, double var1) {
        return parseDouble(var0, var1, Double.MAX_VALUE);
    }

    public static double parseDouble(String var0, double var1, double var3) {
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

    public static ServerPlayerEntity asPlayer(CommandSource var0) {
        if (var0 instanceof ServerPlayerEntity) {
            return (ServerPlayerEntity)var0;
        } else {
            throw new PlayerNotFoundException("You must specify which player you wish to perform this action on.");
        }
    }

    public static ServerPlayerEntity parsePlayer(CommandSource var0, String var1) {
        ServerPlayerEntity var2 = TargetSelector.selectFirstPlayer(var0, var1);
        if (var2 == null) {
            try {
                var2 = MinecraftServer.getInstance().getPlayerManager().get(UUID.fromString(var1));
            } catch (IllegalArgumentException var4) {
            }
        }

        if (var2 == null) {
            var2 = MinecraftServer.getInstance().getPlayerManager().get(var1);
        }

        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    public static Entity parseEntity(CommandSource var0, String var1) {
        return parseEntity(var0, var1, Entity.class);
    }

    public static Entity parseEntity(CommandSource var0, String var1, Class var2) {
        Entity var3 = TargetSelector.selectFirst(var0, var1, var2);
        MinecraftServer var4 = MinecraftServer.getInstance();
        if (var3 == null) {
            var3 = var4.getPlayerManager().get(var1);
        }

        if (var3 == null) {
            try {
                UUID var5 = UUID.fromString(var1);
                var3 = var4.getEntity(var5);
                if (var3 == null) {
                    var3 = var4.getPlayerManager().get(var5);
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

    public static List parseEntities(CommandSource var0, String var1) {
        return TargetSelector.isValid(var1) ? TargetSelector.select(var0, var1, Entity.class) : Lists.newArrayList(parseEntity(var0, var1));
    }

    public static String parsePlayerName(CommandSource var0, String var1) {
        try {
            return parsePlayer(var0, var1).getName();
        } catch (PlayerNotFoundException var3) {
            if (TargetSelector.isValid(var1)) {
                throw var3;
            } else {
                return var1;
            }
        }
    }

    public static String parseEntityName(CommandSource var0, String var1) {
        try {
            return parsePlayer(var0, var1).getName();
        } catch (PlayerNotFoundException var5) {
            try {
                return parseEntity(var0, var1).getUuid().toString();
            } catch (EntityNotFoundException var4) {
                if (TargetSelector.isValid(var1)) {
                    throw var4;
                } else {
                    return var1;
                }
            }
        }
    }

    public static Text parseText(CommandSource var0, String[] var1, int var2) {
        return parseText(var0, var1, var2, false);
    }

    public static Text parseText(CommandSource var0, String[] var1, int var2, boolean var3) {
        LiteralText var4 = new LiteralText("");

        for (int var5 = var2; var5 < var1.length; var5++) {
            if (var5 > var2) {
                var4.append(" ");
            }

            Text var6 = new LiteralText(var1[var5]);
            if (var3) {
                Text var7 = TargetSelector.getSelectionAsText(var0, var1[var5]);
                if (var7 == null) {
                    if (TargetSelector.isValid(var1[var5])) {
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

    public static String parseString(String[] var0, int var1) {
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

    public static AbstractCommand__Coordinate parseTeleportCoordinate(double var0, String var2, boolean var3) {
        return parseTeleportCoordinate(var0, var2, -30000000, 30000000, var3);
    }

    public static AbstractCommand__Coordinate parseTeleportCoordinate(double var0, String var2, int var3, int var4, boolean var5) {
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

        return new AbstractCommand__Coordinate(var7 + (var6 ? var0 : 0.0), var7, var6);
    }

    public static double parseCoordinate(double var0, String var2, boolean var3) {
        return parseCoordinate(var0, var2, -30000000, 30000000, var3);
    }

    public static double parseCoordinate(double var0, String var2, int var3, int var4, boolean var5) {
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

    public static Item parseItem(CommandSource var0, String var1) {
        Identifier var2 = new Identifier(var1);
        Item var3 = (Item)Item.REGISTRY.get(var2);
        if (var3 == null) {
            throw new InvalidNumberException("commands.give.item.notFound", var2);
        } else {
            return var3;
        }
    }

    public static Block parseBlock(CommandSource var0, String var1) {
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

    public static String listArgs(Object[] var0) {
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

    public static Text listText(List var0) {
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

    public static String listArgs(Collection var0) {
        return listArgs(var0.toArray(new String[var0.size()]));
    }

    public static List suggestCoordinate(String[] var0, int var1, BlockPos var2) {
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

    public static List suggestHorizontalCoordinate(String[] var0, int var1, BlockPos var2) {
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

    public static boolean doesStringStartWith(String var0, String var1) {
        return var1.regionMatches(true, 0, var0, 0, var0.length());
    }

    public static List suggestMatching(String[] var0, String... var1) {
        return suggestMatching(var0, Arrays.asList(var1));
    }

    public static List suggestMatching(String[] var0, Collection var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = Lists.newArrayList();
        if (!var1.isEmpty()) {
            for (String var5 : Iterables.transform(var1, Functions.toStringFunction())) {
                if (doesStringStartWith(var2, var5)) {
                    var3.add(var5);
                }
            }

            if (var3.isEmpty()) {
                for (Object var7 : var1) {
                    if (var7 instanceof Identifier && doesStringStartWith(var2, ((Identifier)var7).getPath())) {
                        var3.add(String.valueOf(var7));
                    }
                }
            }
        }

        return var3;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return false;
    }

    public static void sendSuccess(CommandSource var0, Command var1, String var2, Object... var3) {
        sendSuccess(var0, var1, 0, var2, var3);
    }

    public static void sendSuccess(CommandSource var0, Command var1, int var2, String var3, Object... var4) {
        if (listener != null) {
            listener.sendSuccess(var0, var1, var2, var3, var4);
        }
    }

    public static void setListener(CommandListener var0) {
        listener = var0;
    }

    public int compareTo(Command var1) {
        return this.getName().compareTo(var1.getName());
    }
}

