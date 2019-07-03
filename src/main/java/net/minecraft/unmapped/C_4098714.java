package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_4098714 {
    private static final Logger f_6278068 = LogManager.getLogger();
    private String f_4232981;
    private int f_6482152;

    public C_4098714(String string) {
        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            this.f_4232981 = C_0849979.m_9812910("errorMsg", jsonObject, "");
            this.f_6482152 = C_0849979.m_8741628("errorCode", jsonObject, -1);
        } catch (Exception exception) {
            f_6278068.error("Could not parse RealmsError: " + exception.getMessage());
            f_6278068.error("The error was: " + string);
        }
    }

    public String m_1468200() {
        return this.f_4232981;
    }

    public int m_9652854() {
        return this.f_6482152;
    }
}

