package net.minecraft.unmapped;

import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
public class C_82293542 {
    public static C_82293542.C_73170288 m_79092010() {
        File file = new File(Realms.m_29950367(), "realms_persistence.json");
        Gson gson = new Gson();

        try {
            return gson.fromJson(FileUtils.readFileToString(file), C_82293542.C_73170288.class);
        } catch (IOException iOException) {
            return new C_82293542.C_73170288();
        }
    }

    public static void m_09349465(C_82293542.C_73170288 c_73170288) {
        File file = new File(Realms.m_29950367(), "realms_persistence.json");
        Gson gson = new Gson();
        String string = gson.toJson(c_73170288);

        try {
            FileUtils.writeStringToFile(file, string);
        } catch (IOException var5) {
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_73170288 {
        public String f_04159199;
        public boolean f_45414769 = false;

        private C_73170288() {
        }
    }
}

