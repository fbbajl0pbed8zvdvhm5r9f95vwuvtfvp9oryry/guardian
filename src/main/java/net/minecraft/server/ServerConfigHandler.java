package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4960;
import net.minecraft.class_4961;
import net.minecraft.class_4962;
import net.minecraft.class_4963;
import net.minecraft.class_4964;
import net.minecraft.class_4965;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.dedicated.AbstractPropertiesHandler;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.util.ChatUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerConfigHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File BANNED_IPS_FILE = new File("banned-ips.txt");
    public static final File BANNED_PLAYERS_FILE = new File("banned-players.txt");
    public static final File OPERATORS_FILE = new File("ops.txt");
    public static final File WHITE_LIST_FILE = new File("white-list.txt");

    @Environment(EnvType.SERVER)
    static List processSimpleListFile(File var0, Map var1) {
        List var2 = Files.readLines(var0, Charsets.UTF_8);

        for (String var4 : var2) {
            var4 = var4.trim();
            if (!var4.startsWith("#") && var4.length() >= 1) {
                String[] var5 = var4.split("\\|");
                var1.put(var5[0].toLowerCase(Locale.ROOT), var5);
            }
        }

        return var2;
    }

    public static String getPlayerUuidByName(String var0) {
        if (!ChatUtil.isEmpty(var0) && var0.length() <= 16) {
            MinecraftServer var1 = MinecraftServer.getServer();
            GameProfile var2 = var1.getUserCache().findByName(var0);
            if (var2 != null && var2.getId() != null) {
                return var2.getId().toString();
            } else if (!var1.isSinglePlayer() && var1.isOnlineMode()) {
                ArrayList var3 = Lists.newArrayList();
                class_4964 var4 = new class_4964(var1, var3);
                lookupProfile(var1, Lists.newArrayList(var0), var4);
                return var3.size() > 0 && ((GameProfile)var3.get(0)).getId() != null ? ((GameProfile)var3.get(0)).getId().toString() : "";
            } else {
                return PlayerEntity.getUuidFromProfile(new GameProfile(null, var0)).toString();
            }
        } else {
            return var0;
        }
    }

    private static void lookupProfile(MinecraftServer var0, Collection var1, ProfileLookupCallback var2) {
        String[] var3 = Iterators.toArray(Iterators.filter(var1.iterator(), new class_4960()), String.class);
        if (var0.isOnlineMode()) {
            var0.getGameProfileRepo().findProfilesByNames(var3, Agent.MINECRAFT, var2);
        } else {
            for (String var7 : var3) {
                UUID var8 = PlayerEntity.getUuidFromProfile(new GameProfile(null, var7));
                GameProfile var9 = new GameProfile(var8, var7);
                var2.onProfileLookupSucceeded(var9);
            }
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertBannedPlayers(MinecraftServer var0) {
        BannedPlayerList var1 = new BannedPlayerList(PlayerManager.BANNED_PLAYERS_FILE);
        if (BANNED_PLAYERS_FILE.exists() && BANNED_PLAYERS_FILE.isFile()) {
            if (var1.getFile().exists()) {
                try {
                    var1.load();
                } catch (FileNotFoundException var6) {
                    LOGGER.warn("Could not load existing file " + var1.getFile().getName(), var6);
                }
            }

            try {
                HashMap var2 = Maps.newHashMap();
                processSimpleListFile(BANNED_PLAYERS_FILE, var2);
                class_4961 var3 = new class_4961(var0, var2, var1);
                lookupProfile(var0, var2.keySet(), var3);
                var1.save();
                markFileConverted(BANNED_PLAYERS_FILE);
                return true;
            } catch (IOException var4) {
                LOGGER.warn("Could not read old user banlist to convert it!", var4);
                return false;
            } catch (class_2130 var5) {
                LOGGER.error("Conversion failed, please try again later", var5);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertBannedIps(MinecraftServer var0) {
        BannedIpList var1 = new BannedIpList(PlayerManager.BANNED_IPS_FILE);
        if (BANNED_IPS_FILE.exists() && BANNED_IPS_FILE.isFile()) {
            if (var1.getFile().exists()) {
                try {
                    var1.load();
                } catch (FileNotFoundException var11) {
                    LOGGER.warn("Could not load existing file " + var1.getFile().getName(), var11);
                }
            }

            try {
                HashMap var2 = Maps.newHashMap();
                processSimpleListFile(BANNED_IPS_FILE, var2);

                for (String var4 : var2.keySet()) {
                    String[] var5 = (String[])var2.get(var4);
                    Date var6 = var5.length > 1 ? stringToDate(var5[1], null) : null;
                    String var7 = var5.length > 2 ? var5[2] : null;
                    Date var8 = var5.length > 3 ? stringToDate(var5[3], null) : null;
                    String var9 = var5.length > 4 ? var5[4] : null;
                    var1.add(new BannedIpEntry(var4, var6, var7, var8, var9));
                }

                var1.save();
                markFileConverted(BANNED_IPS_FILE);
                return true;
            } catch (IOException var10) {
                LOGGER.warn("Could not parse old ip banlist to convert it!", var10);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertOperators(MinecraftServer var0) {
        OperatorList var1 = new OperatorList(PlayerManager.OPERATORS_FILE);
        if (OPERATORS_FILE.exists() && OPERATORS_FILE.isFile()) {
            if (var1.getFile().exists()) {
                try {
                    var1.load();
                } catch (FileNotFoundException var6) {
                    LOGGER.warn("Could not load existing file " + var1.getFile().getName(), var6);
                }
            }

            try {
                List var2 = Files.readLines(OPERATORS_FILE, Charsets.UTF_8);
                class_4962 var3 = new class_4962(var0, var1);
                lookupProfile(var0, var2, var3);
                var1.save();
                markFileConverted(OPERATORS_FILE);
                return true;
            } catch (IOException var4) {
                LOGGER.warn("Could not read old oplist to convert it!", var4);
                return false;
            } catch (class_2130 var5) {
                LOGGER.error("Conversion failed, please try again later", var5);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertWhitelist(MinecraftServer var0) {
        Whitelist var1 = new Whitelist(PlayerManager.WHITELIST_FILE);
        if (WHITE_LIST_FILE.exists() && WHITE_LIST_FILE.isFile()) {
            if (var1.getFile().exists()) {
                try {
                    var1.load();
                } catch (FileNotFoundException var6) {
                    LOGGER.warn("Could not load existing file " + var1.getFile().getName(), var6);
                }
            }

            try {
                List var2 = Files.readLines(WHITE_LIST_FILE, Charsets.UTF_8);
                class_4963 var3 = new class_4963(var0, var1);
                lookupProfile(var0, var2, var3);
                var1.save();
                markFileConverted(WHITE_LIST_FILE);
                return true;
            } catch (IOException var4) {
                LOGGER.warn("Could not read old whitelist to convert it!", var4);
                return false;
            } catch (class_2130 var5) {
                LOGGER.error("Conversion failed, please try again later", var5);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertPlayerFiles(MinecraftDedicatedServer var0, AbstractPropertiesHandler var1) {
        File var2 = getLevelPlayersFolder(var1);
        File var3 = new File(var2.getParentFile(), "playerdata");
        File var4 = new File(var2.getParentFile(), "unknownplayers");
        if (var2.exists() && var2.isDirectory()) {
            File[] var5 = var2.listFiles();
            ArrayList var6 = Lists.newArrayList();

            for (File var10 : var5) {
                String var11 = var10.getName();
                if (var11.toLowerCase(Locale.ROOT).endsWith(".dat")) {
                    String var12 = var11.substring(0, var11.length() - ".dat".length());
                    if (var12.length() > 0) {
                        var6.add(var12);
                    }
                }
            }

            try {
                String[] var14 = var6.toArray(new String[var6.size()]);
                class_4965 var15 = new class_4965(var0, var3, var4, var2, var14);
                lookupProfile(var0, Lists.newArrayList(var14), var15);
                return true;
            } catch (class_2130 var13) {
                LOGGER.error("Conversion failed, please try again later", var13);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    private static void createDirectory(File var0) {
        if (var0.exists()) {
            if (!var0.isDirectory()) {
                throw new class_2130("Can't create directory " + var0.getName() + " in world save directory.", null);
            }
        } else {
            if (!var0.mkdirs()) {
                throw new class_2130("Can't create directory " + var0.getName() + " in world save directory.", null);
            }
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean checkSuccess(AbstractPropertiesHandler var0) {
        boolean var1 = checkListConversionSuccess(var0);
        return var1 && checkPlayerConversionSuccess(var0);
    }

    @Environment(EnvType.SERVER)
    private static boolean checkListConversionSuccess(AbstractPropertiesHandler var0) {
        boolean var1 = false;
        if (BANNED_PLAYERS_FILE.exists() && BANNED_PLAYERS_FILE.isFile()) {
            var1 = true;
        }

        boolean var2 = false;
        if (BANNED_IPS_FILE.exists() && BANNED_IPS_FILE.isFile()) {
            var2 = true;
        }

        boolean var3 = false;
        if (OPERATORS_FILE.exists() && OPERATORS_FILE.isFile()) {
            var3 = true;
        }

        boolean var4 = false;
        if (WHITE_LIST_FILE.exists() && WHITE_LIST_FILE.isFile()) {
            var4 = true;
        }

        if (!var1 && !var2 && !var3 && !var4) {
            return true;
        }

        LOGGER.warn("**** FAILED TO START THE SERVER AFTER ACCOUNT CONVERSION!");
        LOGGER.warn("** please remove the following files and restart the server:");
        if (var1) {
            LOGGER.warn("* " + BANNED_PLAYERS_FILE.getName());
        }

        if (var2) {
            LOGGER.warn("* " + BANNED_IPS_FILE.getName());
        }

        if (var3) {
            LOGGER.warn("* " + OPERATORS_FILE.getName());
        }

        if (var4) {
            LOGGER.warn("* " + WHITE_LIST_FILE.getName());
        }

        return false;
    }

    @Environment(EnvType.SERVER)
    private static boolean checkPlayerConversionSuccess(AbstractPropertiesHandler var0) {
        File var1 = getLevelPlayersFolder(var0);
        if (!var1.exists() || !var1.isDirectory() || var1.list().length <= 0 && var1.delete()) {
            return true;
        }

        LOGGER.warn("**** DETECTED OLD PLAYER DIRECTORY IN THE WORLD SAVE");
        LOGGER.warn("**** THIS USUALLY HAPPENS WHEN THE AUTOMATIC CONVERSION FAILED IN SOME WAY");
        LOGGER.warn("** please restart the server and if the problem persists, remove the directory '{}'", new Object[]{var1.getPath()});
        return false;
    }

    @Environment(EnvType.SERVER)
    private static File getLevelPlayersFolder(AbstractPropertiesHandler var0) {
        String var1 = var0.getOrDefault("level-name", "world");
        File var2 = new File(var1);
        return new File(var2, "players");
    }

    @Environment(EnvType.SERVER)
    private static void markFileConverted(File var0) {
        File var1 = new File(var0.getName() + ".converted");
        var0.renameTo(var1);
    }

    @Environment(EnvType.SERVER)
    private static Date stringToDate(String var0, Date var1) {
        Date var2;
        try {
            var2 = BanEntry.DATE_FORMAT.parse(var0);
        } catch (ParseException var4) {
            var2 = var1;
        }

        return var2;
    }
}

