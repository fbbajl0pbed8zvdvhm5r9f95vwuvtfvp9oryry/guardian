package net.minecraft.unmapped;

import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import org.apache.commons.io.FileUtils;

@Environment(EnvType.CLIENT)
public class C_3731072 {
    public static C_3731072.C_7103068 m_2065440() {
        File file = new File(Realms.getGameDirectoryPath(), "realms_persistence.json");
        Gson gson = new Gson();

        try {
            return gson.fromJson(FileUtils.readFileToString(file), C_3731072.C_7103068.class);
        } catch (IOException iOException) {
            return new C_3731072.C_7103068();
        }
    }

    public static void m_3852648(C_3731072.C_7103068 c_7103068) {
        File file = new File(Realms.getGameDirectoryPath(), "realms_persistence.json");
        Gson gson = new Gson();
        String string = gson.toJson(c_7103068);

        try {
            FileUtils.writeStringToFile(file, string);
        } catch (IOException var5) {
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_7103068 {
        public String f_3074066;
        public boolean f_7932189 = false;

        private C_7103068() {
        }
    }
}

