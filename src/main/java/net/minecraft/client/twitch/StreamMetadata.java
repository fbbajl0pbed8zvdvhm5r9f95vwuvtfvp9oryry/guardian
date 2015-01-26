package net.minecraft.client.twitch;

import com.google.common.base.Objects;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StreamMetadata {
    private static final Gson GSON = new Gson();
    private final String name;
    private String description;
    private Map<String, String> payload;

    public StreamMetadata(String string, String string2) {
        this.name = string;
        this.description = string2;
    }

    public StreamMetadata(String string) {
        this(string, null);
    }

    public void setDescription(String string) {
        this.description = string;
    }

    public String getDescription() {
        return this.description == null ? this.name : this.description;
    }

    public void put(String string, String string2) {
        if (this.payload == null) {
            this.payload = Maps.newHashMap();
        }

        if (this.payload.size() > 50) {
            throw new IllegalArgumentException("Metadata payload is full, cannot add more to it!");
        }

        if (string == null) {
            throw new IllegalArgumentException("Metadata payload key cannot be null!");
        }

        if (string.length() > 255) {
            throw new IllegalArgumentException("Metadata payload key is too long!");
        }

        if (string2 == null) {
            throw new IllegalArgumentException("Metadata payload value cannot be null!");
        }

        if (string2.length() > 255) {
            throw new IllegalArgumentException("Metadata payload value is too long!");
        }

        this.payload.put(string, string2);
    }

    public String serialize() {
        return this.payload != null && !this.payload.isEmpty() ? GSON.toJson(this.payload) : null;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("name", this.name).add("description", this.description).add("data", this.serialize()).toString();
    }
}

