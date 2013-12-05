package net.minecraft.server.dedicated;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.PlayerManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class DedicatedPlayerManager extends PlayerManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private File field_22931;
    private File field_22932;

    public DedicatedPlayerManager(MinecraftDedicatedServer var1) {
        super(var1);
        this.field_22931 = var1.getFile("ops.txt");
        this.field_22932 = var1.getFile("white-list.txt");
        this.setViewDistance(var1.getIntOrDefault("view-distance", 10));
        this.maxPlayers = var1.getIntOrDefault("max-players", 20);
        this.setWhitelistEnabled(var1.getBooleanOrDefault("white-list", false));
        if (!var1.isSinglePlayer()) {
            this.method_8233().method_22389(true);
            this.method_2008().method_22389(true);
        }

        this.method_8233().method_22395();
        this.method_8233().method_22396();
        this.method_2008().method_22395();
        this.method_2008().method_22396();
        this.loadOpList();
        this.loadWhitelist();
        this.saveOpList();
        if (!this.field_22932.exists()) {
            this.saveWhitelist();
        }
    }

    @Override
    public void setWhitelistEnabled(boolean var1) {
        super.setWhitelistEnabled(var1);
        this.getServer().setProperty("white-list", var1);
        this.getServer().saveAbstractPropertiesHandler();
    }

    @Override
    public void method_8223(String var1) {
        super.method_8223(var1);
        this.saveOpList();
    }

    @Override
    public void method_8225(String var1) {
        super.method_8225(var1);
        this.saveOpList();
    }

    @Override
    public void method_8227(String var1) {
        super.method_8227(var1);
        this.saveWhitelist();
    }

    @Override
    public void method_8228(String var1) {
        super.method_8228(var1);
        this.saveWhitelist();
    }

    @Override
    public void reloadWhitelist() {
        this.loadWhitelist();
    }

    private void loadOpList() {
        try {
            this.method_8236().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.field_22931));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.method_8236().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            LOGGER.warn("Failed to load operators list: " + var3);
        }
    }

    private void saveOpList() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.field_22931, false));

            for (String var3 : this.method_8236()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            LOGGER.warn("Failed to save operators list: " + var4);
        }
    }

    private void loadWhitelist() {
        try {
            this.method_8234().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.field_22932));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.method_8234().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            LOGGER.warn("Failed to load white-list: " + var3);
        }
    }

    private void saveWhitelist() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.field_22932, false));

            for (String var3 : this.method_8234()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            LOGGER.warn("Failed to save white-list: " + var4);
        }
    }

    @Override
    public boolean method_8229(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.isWhitelistEnabled() || this.method_8232(var1) || this.method_8234().contains(var1);
    }

    public MinecraftDedicatedServer getServer() {
        return (MinecraftDedicatedServer)super.getServer();
    }
}

