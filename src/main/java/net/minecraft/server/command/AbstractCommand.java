package net.minecraft.server.command;

import com.google.common.primitives.Doubles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.handler.CommandListener;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public abstract class AbstractCommand implements Command {
    private static CommandListener listener;

    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public List getAliases() {
        return null;
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return var1.canUseCommand(this.getRequiredPermissionLevel(), this.getName());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return null;
    }

    public static int parseInt(CommandSource var0, String var1) {
        try {
            return Integer.parseInt(var1);
        } catch (NumberFormatException var3) {
            throw new InvalidNumberException("commands.generic.num.invalid", var1);
        }
    }

    public static int parseInt(CommandSource var0, String var1, int var2) {
        return parseInt(var0, var1, var2, Integer.MAX_VALUE);
    }

    public static int parseInt(CommandSource var0, String var1, int var2, int var3) {
        int var4 = parseInt(var0, var1);
        if (var4 < var2) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", var4, var2);
        } else if (var4 > var3) {
            throw new InvalidNumberException("commands.generic.num.tooBig", var4, var3);
        } else {
            return var4;
        }
    }

    public static double parseDouble(CommandSource var0, String var1) {
        try {
            double var2 = Double.parseDouble(var1);
            if (!Doubles.isFinite(var2)) {
                throw new InvalidNumberException("commands.generic.num.invalid", var1);
            } else {
                return var2;
            }
        } catch (NumberFormatException var4) {
            throw new InvalidNumberException("commands.generic.num.invalid", var1);
        }
    }

    public static double parseDouble(CommandSource var0, String var1, double var2) {
        return parseDouble(var0, var1, var2, Double.MAX_VALUE);
    }

    public static double parseDouble(CommandSource var0, String var1, double var2, double var4) {
        double var6 = parseDouble(var0, var1);
        if (var6 < var2) {
            throw new InvalidNumberException("commands.generic.double.tooSmall", var6, var2);
        } else if (var6 > var4) {
            throw new InvalidNumberException("commands.generic.double.tooBig", var6, var4);
        } else {
            return var6;
        }
    }

    public static boolean parseBoolean(CommandSource var0, String var1) {
        if (var1.equals("true") || var1.equals("1")) {
            return true;
        } else if (!var1.equals("false") && !var1.equals("0")) {
            throw new CommandException("commands.generic.boolean.invalid", var1);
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
        if (var2 != null) {
            return var2;
        } else {
            var2 = MinecraftServer.getInstance().getPlayerManager().get(var1);
            if (var2 == null) {
                throw new PlayerNotFoundException();
            } else {
                return var2;
            }
        }
    }

    public static String parsePlayerName(CommandSource var0, String var1) {
        ServerPlayerEntity var2 = TargetSelector.selectFirstPlayer(var0, var1);
        if (var2 != null) {
            return var2.getName();
        } else if (TargetSelector.isValid(var1)) {
            throw new PlayerNotFoundException();
        } else {
            return var1;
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
                if (var7 != null) {
                    var6 = var7;
                } else if (TargetSelector.isValid(var1[var5])) {
                    throw new PlayerNotFoundException();
                }
            }

            var4.append(var6);
        }

        return var4;
    }

    public static String parseString(CommandSource var0, String[] var1, int var2) {
        StringBuilder var3 = new StringBuilder();

        for (int var4 = var2; var4 < var1.length; var4++) {
            if (var4 > var2) {
                var3.append(" ");
            }

            String var5 = var1[var4];
            var3.append(var5);
        }

        return var3.toString();
    }

    public static double parseCoordinate(CommandSource var0, double var1, String var3) {
        return parseCoordinate(var0, var1, var3, -30000000, 30000000);
    }

    public static double parseCoordinate(CommandSource var0, double var1, String var3, int var4, int var5) {
        boolean var6 = var3.startsWith("~");
        if (var6 && Double.isNaN(var1)) {
            throw new InvalidNumberException("commands.generic.num.invalid", var1);
        }

        double var7 = var6 ? var1 : 0.0;
        if (!var6 || var3.length() > 1) {
            boolean var9 = var3.contains(".");
            if (var6) {
                var3 = var3.substring(1);
            }

            var7 += parseDouble(var0, var3);
            if (!var9 && !var6) {
                if (var7 >= 0.0) {
                    var7 += 0.5;
                } else {
                    var7 -= 0.5;
                }
            }
        }

        if (var4 != 0 || var5 != 0) {
            if (var7 < var4) {
                throw new InvalidNumberException("commands.generic.double.tooSmall", var7, var4);
            }

            if (var7 > var5) {
                throw new InvalidNumberException("commands.generic.double.tooBig", var7, var5);
            }
        }

        return var7;
    }

    public static Item parseItem(CommandSource var0, String var1) {
        Item var2 = (Item)Item.REGISTRY.get(var1);
        if (var2 == null) {
            try {
                Item var3 = Item.byId(Integer.parseInt(var1));
                if (var3 != null) {
                    TranslatableText var4 = new TranslatableText("commands.generic.deprecatedId", Item.REGISTRY.getKey(var3));
                    var4.getStyle().setColor(Formatting.GRAY);
                    var0.sendMessage(var4);
                }

                var2 = var3;
            } catch (NumberFormatException var5) {
            }
        }

        if (var2 == null) {
            throw new InvalidNumberException("commands.give.notFound", var1);
        } else {
            return var2;
        }
    }

    public static Block parseBlock(CommandSource var0, String var1) {
        if (Block.REGISTRY.containsKey(var1)) {
            return (Block)Block.REGISTRY.get(var1);
        }

        try {
            int var2 = Integer.parseInt(var1);
            if (Block.REGISTRY.containsId(var2)) {
                Block var3 = Block.byId(var2);
                TranslatableText var4 = new TranslatableText("commands.generic.deprecatedId", Block.REGISTRY.getKey(var3));
                var4.getStyle().setColor(Formatting.GRAY);
                var0.sendMessage(var4);
                return var3;
            }
        } catch (NumberFormatException var5) {
        }

        throw new InvalidNumberException("commands.give.notFound", var1);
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

    public static Text listText(Text[] var0) {
        LiteralText var1 = new LiteralText("");

        for (int var2 = 0; var2 < var0.length; var2++) {
            if (var2 > 0) {
                if (var2 == var0.length - 1) {
                    var1.append(" and ");
                } else if (var2 > 0) {
                    var1.append(", ");
                }
            }

            var1.append(var0[var2]);
        }

        return var1;
    }

    public static String listArgs(Collection var0) {
        return listArgs(var0.toArray(new String[var0.size()]));
    }

    public static boolean doesStringStartWith(String var0, String var1) {
        return var1.regionMatches(true, 0, var0, 0, var0.length());
    }

    public static List suggestMatching(String[] var0, String... var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = new ArrayList();

        for (String var7 : var1) {
            if (doesStringStartWith(var2, var7)) {
                var3.add(var7);
            }
        }

        return var3;
    }

    public static List suggestMatching(String[] var0, Iterable var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = new ArrayList();

        for (String var5 : var1) {
            if (doesStringStartWith(var2, var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return false;
    }

    public static void sendSuccess(CommandSource var0, String var1, Object... var2) {
        sendSuccess(var0, 0, var1, var2);
    }

    public static void sendSuccess(CommandSource var0, int var1, String var2, Object... var3) {
        if (listener != null) {
            listener.sendSuccess(var0, var1, var2, var3);
        }
    }

    public static void setListener(CommandListener var0) {
        listener = var0;
    }

    public int compareTo(Command var1) {
        return this.getName().compareTo(var1.getName());
    }
}

