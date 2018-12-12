package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class C_08714030 implements ResourceMetadataSerializer<C_72793465> {
    public C_72793465 m_90596653(JsonObject jsonObject) {
        return new C_72793465(C_72793465.C_68748726.m_53839266(JsonUtils.getStringOrDefault(jsonObject, "hat", "none")));
    }

    @Override
    public String getName() {
        return "villager";
    }
}

