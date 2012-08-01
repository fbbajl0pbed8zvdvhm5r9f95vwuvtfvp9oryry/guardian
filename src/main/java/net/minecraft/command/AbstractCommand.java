package net.minecraft.command;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;

public abstract class AbstractCommand implements Command {
    private static CommandProvider commandProvider = null;

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "/" + this.getCommandName();
    }

    @Override
    public List getAliases() {
        return null;
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return var1.method_3333(this.getCommandName());
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return null;
    }

    public static int getInt(CommandSource var0, String var1) {
        try {
            return Integer.parseInt(var1);
        } catch (NumberFormatException var3) {
            throw new InvalidNumberException("commands.generic.num.invalid", var1);
        }
    }

    public static int method_2888(CommandSource var0, String var1, int var2) {
        return getClampedInt(var0, var1, var2, Integer.MAX_VALUE);
    }

    public static int getClampedInt(CommandSource var0, String var1, int var2, int var3) {
        int var4 = getInt(var0, var1);
        if (var4 < var2) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", var4, var2);
        } else if (var4 > var3) {
            throw new InvalidNumberException("commands.generic.num.tooBig", var4, var3);
        } else {
            return var4;
        }
    }

    public static PlayerEntity method_2895(CommandSource var0) {
        if (var0 instanceof PlayerEntity) {
            return (PlayerEntity)var0;
        } else {
            throw new PlayerNotFoundException("You must specify which player you wish to perform this action on.");
        }
    }

    public static String method_2892(String[] var0, int var1) {
        StringBuilder var2 = new StringBuilder();

        for (int var3 = var1; var3 < var0.length; var3++) {
            if (var3 > var1) {
                var2.append(" ");
            }

            var2.append(var0[var3]);
        }

        return var2.toString();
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

    public static boolean method_2883(String var0, String var1) {
        return var1.regionMatches(true, 0, var0, 0, var0.length());
    }

    public static List method_2894(String[] var0, String... var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = new ArrayList();

        for (String var7 : var1) {
            if (method_2883(var2, var7)) {
                var3.add(var7);
            }
        }

        return var3;
    }

    public static List method_2893(String[] var0, Iterable var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = new ArrayList();

        for (String var5 : var1) {
            if (method_2883(var2, var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    public static void method_2890(CommandSource var0, String var1, Object... var2) {
        method_2886(var0, 0, var1, var2);
    }

    public static void method_2886(CommandSource var0, int var1, String var2, Object... var3) {
        if (commandProvider != null) {
            commandProvider.method_2767(var0, var1, var2, var3);
        }
    }

    public static void setCommandProvider(CommandProvider var0) {
        commandProvider = var0;
    }

    public int compareTo(Command var1) {
        return this.getCommandName().compareTo(var1.getCommandName());
    }
}

