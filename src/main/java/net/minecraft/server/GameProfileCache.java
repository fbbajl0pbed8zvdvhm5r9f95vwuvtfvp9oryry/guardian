package net.minecraft.server;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;

public class GameProfileCache {
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private static boolean onlineMode;
    private final Map<String, GameProfileCache.Entry> profilesByName = Maps.newHashMap();
    private final Map<UUID, GameProfileCache.Entry> profilesByUuid = Maps.newHashMap();
    private final Deque<GameProfile> saveQueue = Lists.newLinkedList();
    private final GameProfileRepository repository;
    protected final Gson gson;
    private final File file;
    private static final ParameterizedType ENTRY_TYPE = new ParameterizedType() {
        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{GameProfileCache.Entry.class};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };

    public GameProfileCache(GameProfileRepository gameProfileRepository, File file) {
        this.repository = gameProfileRepository;
        this.file = file;
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(GameProfileCache.Entry.class, new GameProfileCache.Serializer());
        this.gson = gsonBuilder.create();
        this.load();
    }

    private static GameProfile find(GameProfileRepository gameProfileRepository, String string) {
        final GameProfile[] gameProfiles = new GameProfile[1];
        ProfileLookupCallback profileLookupCallback = new ProfileLookupCallback() {
            @Override
            public void onProfileLookupSucceeded(GameProfile gameProfile) {
                gameProfiles[0] = gameProfile;
            }

            @Override
            public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                gameProfiles[0] = null;
            }
        };
        gameProfileRepository.findProfilesByNames(new String[]{string}, Agent.MINECRAFT, profileLookupCallback);
        if (!isOnlineMode() && gameProfiles[0] == null) {
            UUID uUID = PlayerEntity.getUuid(new GameProfile(null, string));
            GameProfile gameProfile = new GameProfile(uUID, string);
            profileLookupCallback.onProfileLookupSucceeded(gameProfile);
        }

        return gameProfiles[0];
    }

    public static void setOnlineMode(boolean bl) {
        onlineMode = bl;
    }

    private static boolean isOnlineMode() {
        return onlineMode;
    }

    public void add(GameProfile gameProfile) {
        this.add(gameProfile, null);
    }

    private void add(GameProfile gameProfile, Date date) {
        UUID uUID = gameProfile.getId();
        if (date == null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            calendar.add(2, 1);
            date = calendar.getTime();
        }

        String string = gameProfile.getName().toLowerCase(Locale.ROOT);
        GameProfileCache.Entry entry = new GameProfileCache.Entry(gameProfile, date);
        if (this.profilesByUuid.containsKey(uUID)) {
            GameProfileCache.Entry entry2 = this.profilesByUuid.get(uUID);
            this.profilesByName.remove(entry2.getProfile().getName().toLowerCase(Locale.ROOT));
            this.saveQueue.remove(gameProfile);
        }

        this.profilesByName.put(gameProfile.getName().toLowerCase(Locale.ROOT), entry);
        this.profilesByUuid.put(uUID, entry);
        this.saveQueue.addFirst(gameProfile);
        this.save();
    }

    @Nullable
    public GameProfile get(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        GameProfileCache.Entry entry = this.profilesByName.get(string2);
        if (entry != null && new Date().getTime() >= entry.expirationDate.getTime()) {
            this.profilesByUuid.remove(entry.getProfile().getId());
            this.profilesByName.remove(entry.getProfile().getName().toLowerCase(Locale.ROOT));
            this.saveQueue.remove(entry.getProfile());
            entry = null;
        }

        if (entry != null) {
            GameProfile gameProfile = entry.getProfile();
            this.saveQueue.remove(gameProfile);
            this.saveQueue.addFirst(gameProfile);
        } else {
            GameProfile gameProfile2 = find(this.repository, string2);
            if (gameProfile2 != null) {
                this.add(gameProfile2);
                entry = this.profilesByName.get(string2);
            }
        }

        this.save();
        return entry == null ? null : entry.getProfile();
    }

    public String[] getNames() {
        List<String> list = Lists.newArrayList(this.profilesByName.keySet());
        return list.toArray(new String[list.size()]);
    }

    @Nullable
    public GameProfile get(UUID uUID) {
        GameProfileCache.Entry entry = this.profilesByUuid.get(uUID);
        return entry == null ? null : entry.getProfile();
    }

    private GameProfileCache.Entry getEntry(UUID uUID) {
        GameProfileCache.Entry entry = this.profilesByUuid.get(uUID);
        if (entry != null) {
            GameProfile gameProfile = entry.getProfile();
            this.saveQueue.remove(gameProfile);
            this.saveQueue.addFirst(gameProfile);
        }

        return entry;
    }

    public void load() {
        BufferedReader bufferedReader = null;

        try {
            bufferedReader = Files.newReader(this.file, StandardCharsets.UTF_8);
            List<GameProfileCache.Entry> list = JsonUtils.fromJson(this.gson, bufferedReader, ENTRY_TYPE);
            this.profilesByName.clear();
            this.profilesByUuid.clear();
            this.saveQueue.clear();
            if (list != null) {
                for (GameProfileCache.Entry entry : Lists.reverse(list)) {
                    if (entry != null) {
                        this.add(entry.getProfile(), entry.getExpirationDate());
                    }
                }
            }
        } catch (FileNotFoundException var9) {
        } catch (JsonParseException var10) {
        } finally {
            IOUtils.closeQuietly(bufferedReader);
        }
    }

    public void save() {
        String string = this.gson.toJson(this.getSaveQueue(1000));
        BufferedWriter bufferedWriter = null;

        try {
            bufferedWriter = Files.newWriter(this.file, StandardCharsets.UTF_8);
            bufferedWriter.write(string);
            return;
        } catch (FileNotFoundException fileNotFoundException) {
            return;
        } catch (IOException iOException) {
        } finally {
            IOUtils.closeQuietly(bufferedWriter);
        }
    }

    private List<GameProfileCache.Entry> getSaveQueue(int i) {
        List<GameProfileCache.Entry> list = Lists.newArrayList();

        for (GameProfile gameProfile : Lists.newArrayList(Iterators.limit(this.saveQueue.iterator(), i))) {
            GameProfileCache.Entry entry = this.getEntry(gameProfile.getId());
            if (entry != null) {
                list.add(entry);
            }
        }

        return list;
    }

    class Entry {
        private final GameProfile profile;
        private final Date expirationDate;

        private Entry(GameProfile gameProfile, Date date) {
            this.profile = gameProfile;
            this.expirationDate = date;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public Date getExpirationDate() {
            return this.expirationDate;
        }
    }

    class Serializer implements JsonDeserializer<GameProfileCache.Entry>, JsonSerializer<GameProfileCache.Entry> {
        private Serializer() {
        }

        public JsonElement serialize(GameProfileCache.Entry entry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", entry.getProfile().getName());
            UUID uUID = entry.getProfile().getId();
            jsonObject.addProperty("uuid", uUID == null ? "" : uUID.toString());
            jsonObject.addProperty("expiresOn", GameProfileCache.DATE_FORMAT.format(entry.getExpirationDate()));
            return jsonObject;
        }

        public GameProfileCache.Entry deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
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
                            date = GameProfileCache.DATE_FORMAT.parse(jsonElement4.getAsString());
                        } catch (ParseException parseException) {
                            date = null;
                        }
                    }

                    if (string2 != null && string != null) {
                        UUID uUID;
                        try {
                            uUID = UUID.fromString(string);
                        } catch (Throwable throwable) {
                            return null;
                        }

                        return GameProfileCache.this.new Entry(new GameProfile(uUID, string2), date);
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
    }
}

