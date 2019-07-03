package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldTemplatePaginatedList extends C_41700214 {
    private static final Logger f_70209755 = LogManager.getLogger();
    public List<WorldTemplate> f_89320157;
    public int f_20997600;
    public int f_67153928;
    public int f_26157824;

    public WorldTemplatePaginatedList() {
    }

    public WorldTemplatePaginatedList(int i) {
        this.f_89320157 = Collections.emptyList();
        this.f_20997600 = 0;
        this.f_67153928 = i;
        this.f_26157824 = -1;
    }

    public boolean m_63824274() {
        return this.f_20997600 * this.f_67153928 >= this.f_26157824 && this.f_20997600 > 0 && this.f_26157824 > 0 && this.f_67153928 > 0;
    }

    public static WorldTemplatePaginatedList m_14794573(String string) {
        WorldTemplatePaginatedList worldTemplatePaginatedList = new WorldTemplatePaginatedList();
        worldTemplatePaginatedList.f_89320157 = new ArrayList<>();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            if (jsonObject.get("templates").isJsonArray()) {
                Iterator<JsonElement> iterator = jsonObject.get("templates").getAsJsonArray().iterator();

                while (iterator.hasNext()) {
                    worldTemplatePaginatedList.f_89320157.add(WorldTemplate.m_28323121(iterator.next().getAsJsonObject()));
                }
            }

            worldTemplatePaginatedList.f_20997600 = C_91987563.m_95040923("page", jsonObject, 0);
            worldTemplatePaginatedList.f_67153928 = C_91987563.m_95040923("size", jsonObject, 0);
            worldTemplatePaginatedList.f_26157824 = C_91987563.m_95040923("total", jsonObject, 0);
        } catch (Exception exception) {
            f_70209755.error("Could not parse WorldTemplatePaginatedList: " + exception.getMessage());
        }

        return worldTemplatePaginatedList;
    }
}

