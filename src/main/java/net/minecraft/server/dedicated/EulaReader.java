package net.minecraft.server.dedicated;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class EulaReader {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File eulaFile;
    private final boolean eulaAgreedTo;

    public EulaReader(File var1) {
        this.eulaFile = var1;
        this.eulaAgreedTo = this.checkEulaAgreement(var1);
    }

    private boolean checkEulaAgreement(File var1) {
        FileInputStream var2 = null;
        boolean var3 = false;

        try {
            Properties var4 = new Properties();
            var2 = new FileInputStream(var1);
            var4.load(var2);
            var3 = Boolean.parseBoolean(var4.getProperty("eula", "false"));
        } catch (Exception var8) {
            LOGGER.warn("Failed to load " + var1);
            this.createEulaFile();
        } finally {
            IOUtils.closeQuietly(var2);
        }

        return var3;
    }

    public boolean isEulaAgreedTo() {
        return this.eulaAgreedTo;
    }

    public void createEulaFile() {
        FileOutputStream var1 = null;

        try {
            Properties var2 = new Properties();
            var1 = new FileOutputStream(this.eulaFile);
            var2.setProperty("eula", "false");
            var2.store(
                var1,
                "By changing the setting below to TRUE you are indicating your agreement to our EULA (https://account.mojang.com/documents/minecraft_eula)."
            );
        } catch (Exception var6) {
            LOGGER.warn("Failed to save " + this.eulaFile, var6);
        } finally {
            IOUtils.closeQuietly(var1);
        }
    }
}

