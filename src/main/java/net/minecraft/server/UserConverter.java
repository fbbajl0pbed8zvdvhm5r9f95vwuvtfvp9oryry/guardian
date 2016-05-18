package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.ParseException;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.ServerProperties;
import net.minecraft.text.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserConverter {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File IP_BANS_FILE = new File("banned-ips.txt");
    public static final File PLAYER_BANS_FILE = new File("banned-players.txt");
    public static final File OPS_FILE = new File("ops.txt");
    public static final File WHITELIST_FILE = new File("white-list.txt");

    @Environment(EnvType.SERVER)
    static List<String> parsePlayerList(File file, Map<String, String[]> map) throws IOException {
        List<String> list = Files.readLines(file, Charsets.UTF_8);

        for (String string : list) {
            string = string.trim();
            if (!string.startsWith("#") && string.length() >= 1) {
                String[] strings = string.split("\\|");
                map.put(strings[0].toLowerCase(Locale.ROOT), strings);
            }
        }

        return list;
    }

    public static String convertMobOwner(final MinecraftServer minecraftServer, String string) {
        if (!StringUtils.isStringEmpty(string) && string.length() <= 16) {
            GameProfile gameProfile = minecraftServer.getGameProfileCache().get(string);
            if (gameProfile != null && gameProfile.getId() != null) {
                return gameProfile.getId().toString();
            } else if (!minecraftServer.isSingleplayer() && minecraftServer.isOnlineMode()) {
                final List<GameProfile> list = Lists.newArrayList();
                ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(GameProfile gameProfile) {
                        minecraftServer.getGameProfileCache().add(gameProfile);
                        list.add(gameProfile);
                    }

                    @Override
                    public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                        UserConverter.LOGGER.warn("Could not lookup user whitelist entry for {}", gameProfile.getName(), exception);
                    }
                };
                findProfiles(minecraftServer, Lists.newArrayList(string), profileLookupCallback);
                return !list.isEmpty() && list.get(0).getId() != null ? list.get(0).getId().toString() : "";
            } else {
                return PlayerEntity.getUuid(new GameProfile(null, string)).toString();
            }
        } else {
            return string;
        }
    }

    private static void findProfiles(MinecraftServer minecraftServer, Collection<String> collection, ProfileLookupCallback profileLookupCallback) {
        String[] strings = Iterators.toArray(Iterators.filter(collection.iterator(), new Predicate<String>() {
            public boolean apply(@Nullable String string) {
                return !StringUtils.isStringEmpty(string);
            }
        }), String.class);
        if (minecraftServer.isOnlineMode()) {
            minecraftServer.getGameProfileRepository().findProfilesByNames(strings, Agent.MINECRAFT, profileLookupCallback);
        } else {
            for (String string : strings) {
                UUID uUID = PlayerEntity.getUuid(new GameProfile(null, string));
                GameProfile gameProfile = new GameProfile(uUID, string);
                profileLookupCallback.onProfileLookupSucceeded(gameProfile);
            }
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertPlayerBans(final MinecraftServer minecraftServer) {
        final PlayerBans playerBans = new PlayerBans(PlayerManager.PLAYER_BANS_FILE);
        if (PLAYER_BANS_FILE.exists() && PLAYER_BANS_FILE.isFile()) {
            if (playerBans.getFile().exists()) {
                try {
                    playerBans.load();
                } catch (FileNotFoundException fileNotFoundException) {
                    LOGGER.warn("Could not load existing file {}", playerBans.getFile().getName(), fileNotFoundException);
                }
            }

            try {
                final Map<String, String[]> map = Maps.newHashMap();
                parsePlayerList(PLAYER_BANS_FILE, map);
                ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(GameProfile gameProfile) {
                        minecraftServer.getGameProfileCache().add(gameProfile);
                        String[] strings = map.get(gameProfile.getName().toLowerCase(Locale.ROOT));
                        if (strings == null) {
                            UserConverter.LOGGER.warn("Could not convert user banlist entry for {}", new Object[]{gameProfile.getName()});
                            throw new UserConverter.ConversionException("Profile not in the conversionlist");
                        }

                        Date date = strings.length > 1 ? UserConverter.parseDateOrDefault(strings[1], null) : null;
                        String string = strings.length > 2 ? strings[2] : null;
                        Date date2 = strings.length > 3 ? UserConverter.parseDateOrDefault(strings[3], null) : null;
                        String string2 = strings.length > 4 ? strings[4] : null;
                        playerBans.add(new PlayerBanEntry(gameProfile, date, string, date2, string2));
                    }

                    @Override
                    public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                        UserConverter.LOGGER.warn("Could not lookup user banlist entry for {}", gameProfile.getName(), exception);
                        if (!(exception instanceof ProfileNotFoundException)) {
                            throw new UserConverter.ConversionException("Could not request user " + gameProfile.getName() + " from backend systems", exception);
                        }
                    }
                };
                findProfiles(minecraftServer, map.keySet(), profileLookupCallback);
                playerBans.save();
                markUserListConverted(PLAYER_BANS_FILE);
                return true;
            } catch (IOException iOException) {
                LOGGER.warn("Could not read old user banlist to convert it!", iOException);
                return false;
            } catch (UserConverter.ConversionException conversionException) {
                LOGGER.error("Conversion failed, please try again later", conversionException);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertIpBans(MinecraftServer minecraftServer) {
        IpBans ipBans = new IpBans(PlayerManager.IP_BANS_FILE);
        if (IP_BANS_FILE.exists() && IP_BANS_FILE.isFile()) {
            if (ipBans.getFile().exists()) {
                try {
                    ipBans.load();
                } catch (FileNotFoundException fileNotFoundException) {
                    LOGGER.warn("Could not load existing file {}", ipBans.getFile().getName(), fileNotFoundException);
                }
            }

            try {
                Map<String, String[]> map = Maps.newHashMap();
                parsePlayerList(IP_BANS_FILE, map);

                for (String string : map.keySet()) {
                    String[] strings = map.get(string);
                    Date date = strings.length > 1 ? parseDateOrDefault(strings[1], null) : null;
                    String string2 = strings.length > 2 ? strings[2] : null;
                    Date date2 = strings.length > 3 ? parseDateOrDefault(strings[3], null) : null;
                    String string3 = strings.length > 4 ? strings[4] : null;
                    ipBans.add(new IpBanEntry(string, date, string2, date2, string3));
                }

                ipBans.save();
                markUserListConverted(IP_BANS_FILE);
                return true;
            } catch (IOException iOException) {
                LOGGER.warn("Could not parse old ip banlist to convert it!", iOException);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertOps(final MinecraftServer minecraftServer) {
        final Ops ops = new Ops(PlayerManager.OPS_FILE);
        if (OPS_FILE.exists() && OPS_FILE.isFile()) {
            if (ops.getFile().exists()) {
                try {
                    ops.load();
                } catch (FileNotFoundException fileNotFoundException) {
                    LOGGER.warn("Could not load existing file {}", ops.getFile().getName(), fileNotFoundException);
                }
            }

            try {
                List<String> list = Files.readLines(OPS_FILE, Charsets.UTF_8);
                ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(GameProfile gameProfile) {
                        minecraftServer.getGameProfileCache().add(gameProfile);
                        ops.add(new OpEntry(gameProfile, minecraftServer.getOpPermissionLevel(), false));
                    }

                    @Override
                    public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                        UserConverter.LOGGER.warn("Could not lookup oplist entry for {}", gameProfile.getName(), exception);
                        if (!(exception instanceof ProfileNotFoundException)) {
                            throw new UserConverter.ConversionException("Could not request user " + gameProfile.getName() + " from backend systems", exception);
                        }
                    }
                };
                findProfiles(minecraftServer, list, profileLookupCallback);
                ops.save();
                markUserListConverted(OPS_FILE);
                return true;
            } catch (IOException iOException) {
                LOGGER.warn("Could not read old oplist to convert it!", iOException);
                return false;
            } catch (UserConverter.ConversionException conversionException) {
                LOGGER.error("Conversion failed, please try again later", conversionException);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertWhitelist(final MinecraftServer minecraftServer) {
        final Whitelist whitelist = new Whitelist(PlayerManager.WHITELIST_FILE);
        if (WHITELIST_FILE.exists() && WHITELIST_FILE.isFile()) {
            if (whitelist.getFile().exists()) {
                try {
                    whitelist.load();
                } catch (FileNotFoundException fileNotFoundException) {
                    LOGGER.warn("Could not load existing file {}", whitelist.getFile().getName(), fileNotFoundException);
                }
            }

            try {
                List<String> list = Files.readLines(WHITELIST_FILE, Charsets.UTF_8);
                ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(GameProfile gameProfile) {
                        minecraftServer.getGameProfileCache().add(gameProfile);
                        whitelist.add(new WhitelistEntry(gameProfile));
                    }

                    @Override
                    public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                        UserConverter.LOGGER.warn("Could not lookup user whitelist entry for {}", gameProfile.getName(), exception);
                        if (!(exception instanceof ProfileNotFoundException)) {
                            throw new UserConverter.ConversionException("Could not request user " + gameProfile.getName() + " from backend systems", exception);
                        }
                    }
                };
                findProfiles(minecraftServer, list, profileLookupCallback);
                whitelist.save();
                markUserListConverted(WHITELIST_FILE);
                return true;
            } catch (IOException iOException) {
                LOGGER.warn("Could not read old whitelist to convert it!", iOException);
                return false;
            } catch (UserConverter.ConversionException conversionException) {
                LOGGER.error("Conversion failed, please try again later", conversionException);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean convertPlayers(final DedicatedServer dedicatedServer, ServerProperties serverProperties) {
        final File file = getWorldPlayersDir(serverProperties);
        final File file2 = new File(file.getParentFile(), "playerdata");
        final File file3 = new File(file.getParentFile(), "unknownplayers");
        if (file.exists() && file.isDirectory()) {
            File[] files = file.listFiles();
            List<String> list = Lists.newArrayList();

            for (File file4 : files) {
                String string = file4.getName();
                if (string.toLowerCase(Locale.ROOT).endsWith(".dat")) {
                    String string2 = string.substring(0, string.length() - ".dat".length());
                    if (!string2.isEmpty()) {
                        list.add(string2);
                    }
                }
            }

            try {
                final String[] strings = list.toArray(new String[list.size()]);
                ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
                    @Override
                    public void onProfileLookupSucceeded(GameProfile gameProfile) {
                        dedicatedServer.getGameProfileCache().add(gameProfile);
                        UUID uUID = gameProfile.getId();
                        if (uUID == null) {
                            throw new UserConverter.ConversionException("Missing UUID for user profile " + gameProfile.getName());
                        }

                        this.convertPlayerFile(file2, this.getPlayerFileName(gameProfile), uUID.toString());
                    }

                    @Override
                    public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                        UserConverter.LOGGER.warn("Could not lookup user uuid for {}", gameProfile.getName(), exception);
                        if (exception instanceof ProfileNotFoundException) {
                            String string = this.getPlayerFileName(gameProfile);
                            this.convertPlayerFile(file3, string, string);
                        } else {
                            throw new UserConverter.ConversionException("Could not request user " + gameProfile.getName() + " from backend systems", exception);
                        }
                    }

                    private void convertPlayerFile(File filex, String string, String string2) {
                        File file2x = new File(file, string + ".dat");
                        File file3x = new File(file, string2 + ".dat");
                        UserConverter.mkdirs(file);
                        if (!file2x.renameTo(file3x)) {
                            throw new UserConverter.ConversionException("Could not convert file for " + string);
                        }
                    }

                    private String getPlayerFileName(GameProfile gameProfile) {
                        String string = null;

                        for (String string2 : strings) {
                            if (string2 != null && string2.equalsIgnoreCase(gameProfile.getName())) {
                                string = string2;
                                break;
                            }
                        }

                        if (string == null) {
                            throw new UserConverter.ConversionException("Could not find the filename for " + gameProfile.getName() + " anymore");
                        } else {
                            return string;
                        }
                    }
                };
                findProfiles(dedicatedServer, Lists.newArrayList(strings), profileLookupCallback);
                return true;
            } catch (UserConverter.ConversionException conversionException) {
                LOGGER.error("Conversion failed, please try again later", conversionException);
                return false;
            }
        } else {
            return true;
        }
    }

    @Environment(EnvType.SERVER)
    private static void mkdirs(File file) {
        if (file.exists()) {
            if (!file.isDirectory()) {
                throw new UserConverter.ConversionException("Can't create directory " + file.getName() + " in world save directory.");
            }
        } else {
            if (!file.mkdirs()) {
                throw new UserConverter.ConversionException("Can't create directory " + file.getName() + " in world save directory.");
            }
        }
    }

    @Environment(EnvType.SERVER)
    public static boolean areUsersConverted(ServerProperties serverProperties) {
        boolean bl = areUserListsConverted(serverProperties);
        return bl && arePlayersConverted(serverProperties);
    }

    @Environment(EnvType.SERVER)
    private static boolean areUserListsConverted(ServerProperties serverProperties) {
        boolean bl = false;
        if (PLAYER_BANS_FILE.exists() && PLAYER_BANS_FILE.isFile()) {
            bl = true;
        }

        boolean bl2 = false;
        if (IP_BANS_FILE.exists() && IP_BANS_FILE.isFile()) {
            bl2 = true;
        }

        boolean bl3 = false;
        if (OPS_FILE.exists() && OPS_FILE.isFile()) {
            bl3 = true;
        }

        boolean bl4 = false;
        if (WHITELIST_FILE.exists() && WHITELIST_FILE.isFile()) {
            bl4 = true;
        }

        if (!bl && !bl2 && !bl3 && !bl4) {
            return true;
        }

        LOGGER.warn("**** FAILED TO START THE SERVER AFTER ACCOUNT CONVERSION!");
        LOGGER.warn("** please remove the following files and restart the server:");
        if (bl) {
            LOGGER.warn("* {}", new Object[]{PLAYER_BANS_FILE.getName()});
        }

        if (bl2) {
            LOGGER.warn("* {}", new Object[]{IP_BANS_FILE.getName()});
        }

        if (bl3) {
            LOGGER.warn("* {}", new Object[]{OPS_FILE.getName()});
        }

        if (bl4) {
            LOGGER.warn("* {}", new Object[]{WHITELIST_FILE.getName()});
        }

        return false;
    }

    @Environment(EnvType.SERVER)
    private static boolean arePlayersConverted(ServerProperties serverProperties) {
        File file = getWorldPlayersDir(serverProperties);
        if (!file.exists() || !file.isDirectory() || file.list().length <= 0 && file.delete()) {
            return true;
        }

        LOGGER.warn("**** DETECTED OLD PLAYER DIRECTORY IN THE WORLD SAVE");
        LOGGER.warn("**** THIS USUALLY HAPPENS WHEN THE AUTOMATIC CONVERSION FAILED IN SOME WAY");
        LOGGER.warn("** please restart the server and if the problem persists, remove the directory '{}'", new Object[]{file.getPath()});
        return false;
    }

    @Environment(EnvType.SERVER)
    private static File getWorldPlayersDir(ServerProperties serverProperties) {
        String string = serverProperties.getString("level-name", "world");
        File file = new File(string);
        return new File(file, "players");
    }

    @Environment(EnvType.SERVER)
    private static void markUserListConverted(File file) {
        File file2 = new File(file.getName() + ".converted");
        file.renameTo(file2);
    }

    @Environment(EnvType.SERVER)
    private static Date parseDateOrDefault(String string, Date date) {
        Date date2;
        try {
            date2 = BanEntry.DATE_FORMAT.parse(string);
        } catch (ParseException parseException) {
            date2 = date;
        }

        return date2;
    }

    @Environment(EnvType.SERVER)
    static class ConversionException extends RuntimeException {
        private ConversionException(String string, Throwable throwable) {
            super(string, throwable);
        }

        private ConversionException(String string) {
            super(string);
        }
    }
}

