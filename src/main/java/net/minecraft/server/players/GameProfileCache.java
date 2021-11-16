package net.minecraft.server.players;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.world.entity.player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameProfileCache {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int GAMEPROFILES_MRU_LIMIT = 1000;
    private static final int GAMEPROFILES_EXPIRATION_MONTHS = 1;
    private static boolean usesAuthentication;
    private final Map<String, GameProfileInfo> profilesByName = Maps.newConcurrentMap();
    private final Map<UUID, GameProfileInfo> profilesByUUID = Maps.newConcurrentMap();
    private final Map<String, CompletableFuture<Optional<GameProfile>>> requests = Maps.newConcurrentMap();
    private final GameProfileRepository profileRepository;
    private final Gson gson = (new GsonBuilder()).create();
    private final File file;
    private final AtomicLong operationCount = new AtomicLong();
    @Nullable
    private Executor executor;

    public GameProfileCache(GameProfileRepository gameProfileRepository, File file) {
        this.profileRepository = gameProfileRepository;
        this.file = file;
        Lists.reverse(this.load()).forEach(this::safeAdd);
    }

    private void safeAdd(GameProfileInfo gameProfileInfo) {
        GameProfile gameProfile = gameProfileInfo.getProfile();
        gameProfileInfo.setLastAccess(this.getNextOperation());
        String string = gameProfile.getName();
        if (string != null) {
            this.profilesByName.put(string.toLowerCase(Locale.ROOT), gameProfileInfo);
        }

        UUID uUID = gameProfile.getId();
        if (uUID != null) {
            this.profilesByUUID.put(uUID, gameProfileInfo);
        }

    }

    private static Optional<GameProfile> lookupGameProfile(GameProfileRepository gameProfileRepository, String string) {
        final AtomicReference<GameProfile> atomicReference = new AtomicReference();
        ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
            public void onProfileLookupSucceeded(GameProfile gameProfile) {
                atomicReference.set(gameProfile);
            }

            public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                atomicReference.set((Object)null);
            }
        };
        gameProfileRepository.findProfilesByNames(new String[]{string}, Agent.MINECRAFT, profileLookupCallback);
        GameProfile gameProfile = (GameProfile)atomicReference.get();
        if (!usesAuthentication() && gameProfile == null) {
            UUID uUID = Player.createPlayerUUID(new GameProfile((UUID)null, string));
            return Optional.of(new GameProfile(uUID, string));
        } else {
            return Optional.ofNullable(gameProfile);
        }
    }

    public static void setUsesAuthentication(boolean bl) {
        usesAuthentication = bl;
    }

    private static boolean usesAuthentication() {
        return usesAuthentication;
    }

    public void add(GameProfile gameProfile) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(2, 1);
        Date date = calendar.getTime();
        GameProfileInfo gameProfileInfo = new GameProfileInfo(gameProfile, date);
        this.safeAdd(gameProfileInfo);
        this.save();
    }

    private long getNextOperation() {
        return this.operationCount.incrementAndGet();
    }

    public Optional<GameProfile> get(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        GameProfileInfo gameProfileInfo = (GameProfileInfo)this.profilesByName.get(string2);
        boolean bl = false;
        if (gameProfileInfo != null && (new Date()).getTime() >= gameProfileInfo.expirationDate.getTime()) {
            this.profilesByUUID.remove(gameProfileInfo.getProfile().getId());
            this.profilesByName.remove(gameProfileInfo.getProfile().getName().toLowerCase(Locale.ROOT));
            bl = true;
            gameProfileInfo = null;
        }

        Optional optional2;
        if (gameProfileInfo != null) {
            gameProfileInfo.setLastAccess(this.getNextOperation());
            optional2 = Optional.of(gameProfileInfo.getProfile());
        } else {
            optional2 = lookupGameProfile(this.profileRepository, string2);
            if (optional2.isPresent()) {
                this.add((GameProfile)optional2.get());
                bl = false;
            }
        }

        if (bl) {
            this.save();
        }

        return optional2;
    }

    public void getAsync(String string, Consumer<Optional<GameProfile>> consumer) {
        if (this.executor == null) {
            throw new IllegalStateException("No executor");
        } else {
            CompletableFuture<Optional<GameProfile>> completableFuture = (CompletableFuture)this.requests.get(string);
            if (completableFuture != null) {
                this.requests.put(string, completableFuture.whenCompleteAsync((optional, throwable) -> {
                    consumer.accept(optional);
                }, this.executor));
            } else {
                this.requests.put(string, CompletableFuture.supplyAsync(() -> {
                    return this.get(string);
                }, Util.backgroundExecutor()).whenCompleteAsync((optional, throwable) -> {
                    this.requests.remove(string);
                }, this.executor).whenCompleteAsync((optional, throwable) -> {
                    consumer.accept(optional);
                }, this.executor));
            }

        }
    }

    public Optional<GameProfile> get(UUID uUID) {
        GameProfileInfo gameProfileInfo = (GameProfileInfo)this.profilesByUUID.get(uUID);
        if (gameProfileInfo == null) {
            return Optional.empty();
        } else {
            gameProfileInfo.setLastAccess(this.getNextOperation());
            return Optional.of(gameProfileInfo.getProfile());
        }
    }

    public void setExecutor(Executor executor) {
        this.executor = executor;
    }

    public void clearExecutor() {
        this.executor = null;
    }

    private static DateFormat createDateFormat() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    }

    public List<GameProfileInfo> load() {
        List<GameProfileInfo> list = Lists.newArrayList();

        try {
            Reader reader = Files.newReader(this.file, StandardCharsets.UTF_8);

            label54: {
                ArrayList var4;
                try {
                    JsonArray jsonArray = (JsonArray)this.gson.fromJson((Reader)reader, (Class)JsonArray.class);
                    if (jsonArray != null) {
                        DateFormat dateFormat = createDateFormat();
                        jsonArray.forEach((jsonElement) -> {
                            Optional var10000 = readGameProfile(jsonElement, dateFormat);
                            Objects.requireNonNull(list);
                            var10000.ifPresent(list::add);
                        });
                        break label54;
                    }

                    var4 = list;
                } catch (Throwable var6) {
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (Throwable var5) {
                            var6.addSuppressed(var5);
                        }
                    }

                    throw var6;
                }

                if (reader != null) {
                    reader.close();
                }

                return var4;
            }

            if (reader != null) {
                reader.close();
            }
        } catch (FileNotFoundException var7) {
        } catch (JsonParseException | IOException var8) {
            LOGGER.warn((String)"Failed to load profile cache {}", (Object)this.file, (Object)var8);
        }

        return list;
    }

    public void save() {
        JsonArray jsonArray = new JsonArray();
        DateFormat dateFormat = createDateFormat();
        this.getTopMRUProfiles(1000).forEach((gameProfileInfo) -> {
            jsonArray.add(writeGameProfile(gameProfileInfo, dateFormat));
        });
        String string = this.gson.toJson((JsonElement)jsonArray);

        try {
            Writer writer = Files.newWriter(this.file, StandardCharsets.UTF_8);

            try {
                writer.write(string);
            } catch (Throwable var8) {
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                    }
                }

                throw var8;
            }

            if (writer != null) {
                writer.close();
            }
        } catch (IOException var9) {
        }

    }

    private Stream<GameProfileInfo> getTopMRUProfiles(int i) {
        return ImmutableList.copyOf(this.profilesByUUID.values()).stream().sorted(Comparator.comparing(GameProfileInfo::getLastAccess).reversed()).limit((long)i);
    }

    private static JsonElement writeGameProfile(GameProfileInfo gameProfileInfo, DateFormat dateFormat) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("name", gameProfileInfo.getProfile().getName());
        UUID uUID = gameProfileInfo.getProfile().getId();
        jsonObject.addProperty("uuid", uUID == null ? "" : uUID.toString());
        jsonObject.addProperty("expiresOn", dateFormat.format(gameProfileInfo.getExpirationDate()));
        return jsonObject;
    }

    private static Optional<GameProfileInfo> readGameProfile(JsonElement jsonElement, DateFormat dateFormat) {
        if (jsonElement.isJsonObject()) {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            JsonElement jsonElement2 = jsonObject.get("name");
            JsonElement jsonElement3 = jsonObject.get("uuid");
            JsonElement jsonElement4 = jsonObject.get("expiresOn");
            if (jsonElement2 != null && jsonElement3 != null) {
                String string = jsonElement3.getAsString();
                String string2 = jsonElement2.getAsString();
                Date date = null;
                if (jsonElement4 != null) {
                    try {
                        date = dateFormat.parse(jsonElement4.getAsString());
                    } catch (ParseException var12) {
                    }
                }

                if (string2 != null && string != null && date != null) {
                    UUID uUID2;
                    try {
                        uUID2 = UUID.fromString(string);
                    } catch (Throwable var11) {
                        return Optional.empty();
                    }

                    return Optional.of(new GameProfileInfo(new GameProfile(uUID2, string2), date));
                } else {
                    return Optional.empty();
                }
            } else {
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    private static class GameProfileInfo {
        private final GameProfile profile;
        final Date expirationDate;
        private volatile long lastAccess;

        GameProfileInfo(GameProfile gameProfile, Date date) {
            this.profile = gameProfile;
            this.expirationDate = date;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public Date getExpirationDate() {
            return this.expirationDate;
        }

        public void setLastAccess(long l) {
            this.lastAccess = l;
        }

        public long getLastAccess() {
            return this.lastAccess;
        }
    }
}

