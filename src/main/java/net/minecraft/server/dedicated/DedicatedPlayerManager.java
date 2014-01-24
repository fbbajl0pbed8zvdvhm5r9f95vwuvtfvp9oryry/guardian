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
    private File optionFile;
    private File whitelistFile;

    public DedicatedPlayerManager(DedicatedServer var1) {
        super(var1);
        this.optionFile = var1.getFile("ops.txt");
        this.whitelistFile = var1.getFile("white-list.txt");
        this.updateViewDistance(var1.getIntProperty("view-distance", 10));
        this.maxPlayerCount = var1.getIntProperty("max-players", 20);
        this.setEnforceWhitelist(var1.getBooleanProperty("white-list", false));
        if (!var1.isSingleplayer()) {
            this.getBans().setEnabled(true);
            this.getIpBans().setEnabled(true);
        }

        this.getBans().load();
        this.getBans().save();
        this.getIpBans().load();
        this.getIpBans().save();
        this.loadOps();
        this.loadWhitelist();
        this.saveOps();
        if (!this.whitelistFile.exists()) {
            this.saveWhitelist();
        }
    }

    @Override
    public void setEnforceWhitelist(boolean var1) {
        super.setEnforceWhitelist(var1);
        this.getServer().setProperty("white-list", var1);
        this.getServer().saveProperties();
    }

    @Override
    public void addOp(String var1) {
        super.addOp(var1);
        this.saveOps();
    }

    @Override
    public void removeOp(String var1) {
        super.removeOp(var1);
        this.saveOps();
    }

    @Override
    public void removeFromWhitelist(String var1) {
        super.removeFromWhitelist(var1);
        this.saveWhitelist();
    }

    @Override
    public void addToWhitelist(String var1) {
        super.addToWhitelist(var1);
        this.saveWhitelist();
    }

    @Override
    public void reloadWhitelist() {
        this.loadWhitelist();
    }

    private void loadOps() {
        try {
            this.getOps().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.optionFile));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.getOps().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            LOGGER.warn("Failed to load operators list: " + var3);
        }
    }

    private void saveOps() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.optionFile, false));

            for (String var3 : this.getOps()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            LOGGER.warn("Failed to save operators list: " + var4);
        }
    }

    private void loadWhitelist() {
        try {
            this.getWhitelist().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.whitelistFile));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.getWhitelist().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            LOGGER.warn("Failed to load white-list: " + var3);
        }
    }

    private void saveWhitelist() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.whitelistFile, false));

            for (String var3 : this.getWhitelist()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            LOGGER.warn("Failed to save white-list: " + var4);
        }
    }

    @Override
    public boolean isWhitelisted(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.isWhitelistEnforced() || this.isOp(var1) || this.getWhitelist().contains(var1);
    }

    public DedicatedServer getServer() {
        return (DedicatedServer)super.getServer();
    }
}

