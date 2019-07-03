package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_84403597 {
    private static final Logger f_01705689 = LogManager.getLogger();
    private String f_90927979;
    private int f_22919303;

    public C_84403597(String string) {
        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            this.f_90927979 = C_91987563.m_42525823("errorMsg", jsonObject, "");
            this.f_22919303 = C_91987563.m_95040923("errorCode", jsonObject, -1);
        } catch (Exception exception) {
            f_01705689.error("Could not parse RealmsError: " + exception.getMessage());
            f_01705689.error("The error was: " + string);
        }
    }

    public String m_76631351() {
        return this.f_90927979;
    }

    public int m_43749723() {
        return this.f_22919303;
    }
}

