package net.minecraft.command;

import com.google.common.primitives.Doubles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.PlayerSelector;

public abstract class AbstractCommand implements Command {
    private static CommandProvider commandProvider;

    public int getPermissionLevel() {
        return 4;
    }

    @Override
    public List getAliases() {
        return null;
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return var1.canUseCommand(this.getPermissionLevel(), this.getCommandName());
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

    public static double getDouble(CommandSource var0, String var1) {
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

    public static double method_6334(CommandSource var0, String var1, double var2) {
        return getClampedDouble(var0, var1, var2, Double.MAX_VALUE);
    }

    public static double getClampedDouble(CommandSource var0, String var1, double var2, double var4) {
        double var6 = getDouble(var0, var1);
        if (var6 < var2) {
            throw new InvalidNumberException("commands.generic.double.tooSmall", var6, var2);
        } else if (var6 > var4) {
            throw new InvalidNumberException("commands.generic.double.tooBig", var6, var4);
        } else {
            return var6;
        }
    }

    public static boolean getBoolean(CommandSource var0, String var1) {
        if (var1.equals("true") || var1.equals("1")) {
            return true;
        } else if (!var1.equals("false") && !var1.equals("0")) {
            throw new CommandException("commands.generic.boolean.invalid", var1);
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
        if (var2 != null) {
            return var2;
        } else {
            var2 = MinecraftServer.getServer().getPlayerManager().getPlayer(var1);
            if (var2 == null) {
                throw new PlayerNotFoundException();
            } else {
                return var2;
            }
        }
    }

    public static String method_5468(CommandSource var0, String var1) {
        ServerPlayerEntity var2 = PlayerSelector.selectPlayer(var0, var1);
        if (var2 != null) {
            return var2.getTranslationKey();
        } else if (PlayerSelector.method_4091(var1)) {
            throw new PlayerNotFoundException();
        } else {
            return var1;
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
                if (var7 != null) {
                    var6 = var7;
                } else if (PlayerSelector.method_4091(var1[var5])) {
                    throw new PlayerNotFoundException();
                }
            }

            var4.append(var6);
        }

        return var4;
    }

    public static String method_8408(CommandSource var0, String[] var1, int var2) {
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

    public static double method_6332(CommandSource var0, double var1, String var3) {
        return method_6333(var0, var1, var3, -30000000, 30000000);
    }

    public static double method_6333(CommandSource var0, double var1, String var3, int var4, int var5) {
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

            var7 += getDouble(var0, var3);
            if (!var9 && !var6) {
                var7 += 0.5;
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

    public static Item getItem(CommandSource var0, String var1) {
        Item var2 = (Item)Item.REGISTRY.get(var1);
        if (var2 == null) {
            try {
                Item var3 = Item.byRawId(Integer.parseInt(var1));
                if (var3 != null) {
                    TranslatableText var4 = new TranslatableText("commands.generic.deprecatedId", Item.REGISTRY.getId(var3));
                    var4.getStyle().setFormatting(Formatting.GRAY);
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

    public static Block getBlock(CommandSource var0, String var1) {
        if (Block.REGISTRY.containsKey(var1)) {
            return (Block)Block.REGISTRY.get(var1);
        }

        try {
            int var2 = Integer.parseInt(var1);
            if (Block.REGISTRY.hasId(var2)) {
                Block var3 = Block.getById(var2);
                TranslatableText var4 = new TranslatableText("commands.generic.deprecatedId", Block.REGISTRY.getId(var3));
                var4.getStyle().setFormatting(Formatting.GRAY);
                var0.sendMessage(var4);
                return var3;
            }
        } catch (NumberFormatException var5) {
        }

        throw new InvalidNumberException("commands.give.notFound", var1);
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

    public static Text method_8407(Text[] var0) {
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

    public static String concat(Collection var0) {
        return concat(var0.toArray(new String[var0.size()]));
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

