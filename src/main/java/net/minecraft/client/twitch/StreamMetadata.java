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
    private Map payload;

    public StreamMetadata(String var1, String var2) {
        this.name = var1;
        this.description = var2;
    }

    public StreamMetadata(String var1) {
        this(var1, null);
    }

    public void setDescription(String var1) {
        this.description = var1;
    }

    public String getDescription() {
        return this.description == null ? this.name : this.description;
    }

    public void put(String var1, String var2) {
        if (this.payload == null) {
            this.payload = Maps.newHashMap();
        }

        if (this.payload.size() > 50) {
            throw new IllegalArgumentException("Metadata payload is full, cannot add more to it!");
        }

        if (var1 == null) {
            throw new IllegalArgumentException("Metadata payload key cannot be null!");
        }

        if (var1.length() > 255) {
            throw new IllegalArgumentException("Metadata payload key is too long!");
        }

        if (var2 == null) {
            throw new IllegalArgumentException("Metadata payload value cannot be null!");
        }

        if (var2.length() > 255) {
            throw new IllegalArgumentException("Metadata payload value is too long!");
        }

        this.payload.put(var1, var2);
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

