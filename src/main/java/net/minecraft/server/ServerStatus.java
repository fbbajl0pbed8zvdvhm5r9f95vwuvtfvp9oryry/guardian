package net.minecraft.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;
import java.util.UUID;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;

public class ServerStatus {
    private Text description;
    private ServerStatus.Players players;
    private ServerStatus.Version version;
    private String favicon;

    public Text getDescription() {
        return this.description;
    }

    public void setDescription(Text text) {
        this.description = text;
    }

    public ServerStatus.Players getPlayers() {
        return this.players;
    }

    public void setPlayers(ServerStatus.Players players) {
        this.players = players;
    }

    public ServerStatus.Version getVersion() {
        return this.version;
    }

    public void setVersion(ServerStatus.Version version) {
        this.version = version;
    }

    public void setFavicon(String string) {
        this.favicon = string;
    }

    public String getFavicon() {
        return this.favicon;
    }

    public static class Players {
        private final int max;
        private final int online;
        private GameProfile[] profiles;

        public Players(int i, int j) {
            this.max = i;
            this.online = j;
        }

        public int getMax() {
            return this.max;
        }

        public int getOnline() {
            return this.online;
        }

        public GameProfile[] get() {
            return this.profiles;
        }

        public void set(GameProfile[] gameProfiles) {
            this.profiles = gameProfiles;
        }

        public static class Serializer implements JsonDeserializer<ServerStatus.Players>, JsonSerializer<ServerStatus.Players> {
            public ServerStatus.Players deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "players");
                ServerStatus.Players players = new ServerStatus.Players(JsonUtils.getInteger(jsonObject, "max"), JsonUtils.getInteger(jsonObject, "online"));
                if (JsonUtils.hasJsonArray(jsonObject, "sample")) {
                    JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "sample");
                    if (jsonArray.size() > 0) {
                        GameProfile[] gameProfiles = new GameProfile[jsonArray.size()];

                        for (int i = 0; i < gameProfiles.length; i++) {
                            JsonObject jsonObject2 = JsonUtils.asJsonObject(jsonArray.get(i), "player[" + i + "]");
                            String string = JsonUtils.getString(jsonObject2, "id");
                            gameProfiles[i] = new GameProfile(UUID.fromString(string), JsonUtils.getString(jsonObject2, "name"));
                        }

                        players.set(gameProfiles);
                    }
                }

                return players;
            }

            public JsonElement serialize(ServerStatus.Players players, Type type, JsonSerializationContext jsonSerializationContext) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("max", players.getMax());
                jsonObject.addProperty("online", players.getOnline());
                if (players.get() != null && players.get().length > 0) {
                    JsonArray jsonArray = new JsonArray();

                    for (int i = 0; i < players.get().length; i++) {
                        JsonObject jsonObject2 = new JsonObject();
                        UUID uUID = players.get()[i].getId();
                        jsonObject2.addProperty("id", uUID == null ? "" : uUID.toString());
                        jsonObject2.addProperty("name", players.get()[i].getName());
                        jsonArray.add(jsonObject2);
                    }

                    jsonObject.add("sample", jsonArray);
                }

                return jsonObject;
            }
        }
    }

    public static class Serializer implements JsonDeserializer<ServerStatus>, JsonSerializer<ServerStatus> {
        public ServerStatus deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "status");
            ServerStatus serverStatus = new ServerStatus();
            if (jsonObject.has("description")) {
                serverStatus.setDescription(jsonDeserializationContext.deserialize(jsonObject.get("description"), Text.class));
            }

            if (jsonObject.has("players")) {
                serverStatus.setPlayers(jsonDeserializationContext.deserialize(jsonObject.get("players"), ServerStatus.Players.class));
            }

            if (jsonObject.has("version")) {
                serverStatus.setVersion(jsonDeserializationContext.deserialize(jsonObject.get("version"), ServerStatus.Version.class));
            }

            if (jsonObject.has("favicon")) {
                serverStatus.setFavicon(JsonUtils.getString(jsonObject, "favicon"));
            }

            return serverStatus;
        }

        public JsonElement serialize(ServerStatus serverStatus, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (serverStatus.getDescription() != null) {
                jsonObject.add("description", jsonSerializationContext.serialize(serverStatus.getDescription()));
            }

            if (serverStatus.getPlayers() != null) {
                jsonObject.add("players", jsonSerializationContext.serialize(serverStatus.getPlayers()));
            }

            if (serverStatus.getVersion() != null) {
                jsonObject.add("version", jsonSerializationContext.serialize(serverStatus.getVersion()));
            }

            if (serverStatus.getFavicon() != null) {
                jsonObject.addProperty("favicon", serverStatus.getFavicon());
            }

            return jsonObject;
        }
    }

    public static class Version {
        private final String name;
        private final int protocol;

        public Version(String string, int i) {
            this.name = string;
            this.protocol = i;
        }

        public String getName() {
            return this.name;
        }

        public int getProtocol() {
            return this.protocol;
        }

        public static class Serializer implements JsonDeserializer<ServerStatus.Version>, JsonSerializer<ServerStatus.Version> {
            public ServerStatus.Version deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "version");
                return new ServerStatus.Version(JsonUtils.getString(jsonObject, "name"), JsonUtils.getInteger(jsonObject, "protocol"));
            }

            public JsonElement serialize(ServerStatus.Version version, Type type, JsonSerializationContext jsonSerializationContext) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("name", version.getName());
                jsonObject.addProperty("protocol", version.getProtocol());
                return jsonObject;
            }
        }
    }
}

