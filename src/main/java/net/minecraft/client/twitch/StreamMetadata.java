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
    private String desc;
    private Map map;

    public StreamMetadata(String var1, String var2) {
        this.name = var1;
        this.desc = var2;
    }

    public StreamMetadata(String var1) {
        this(var1, null);
    }

    public void setDescription(String var1) {
        this.desc = var1;
    }

    public String getDescription() {
        return this.desc == null ? this.name : this.desc;
    }

    public void put(String var1, String var2) {
        if (this.map == null) {
            this.map = Maps.newHashMap();
        }

        if (this.map.size() > 50) {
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

        this.map.put(var1, var2);
    }

    public String toJson() {
        return this.map != null && !this.map.isEmpty() ? GSON.toJson(this.map) : null;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("name", this.name).add("description", this.desc).add("data", this.toJson()).toString();
    }
}

