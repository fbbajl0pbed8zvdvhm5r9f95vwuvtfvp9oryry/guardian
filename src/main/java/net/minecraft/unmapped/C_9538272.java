package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class C_9538272 implements ResourceMetadataSerializer<C_0056430> {
    public C_0056430 deserialize(JsonObject jsonObject) {
        return new C_0056430(C_0056430.C_7345109.m_1686050(JsonUtils.getStringOrDefault(jsonObject, "hat", "none")));
    }

    @Override
    public String getName() {
        return "villager";
    }
}

