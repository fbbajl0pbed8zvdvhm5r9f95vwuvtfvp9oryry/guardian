import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.PlayerManager;
import net.minecraft.unmapped.C_75791876;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class ld extends PlayerManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private File e;
    private File f;

    public ld(C_75791876 var1) {
        super(var1);
        this.e = var1.getFile("ops.txt");
        this.f = var1.getFile("white-list.txt");
        this.viewDistance = var1.a("view-distance", 10);
        this.maxPlayerCount = var1.a("max-players", 20);
        this.setEnforceWhitelist(var1.a("white-list", false));
        if (!var1.isSingleplayer()) {
            this.getBans().setEnabled(true);
            this.getIpBans().setEnabled(true);
        }

        this.getBans().e();
        this.getBans().save();
        this.getIpBans().e();
        this.getIpBans().save();
        this.t();
        this.v();
        this.u();
        if (!this.f.exists()) {
            this.w();
        }
    }

    @Override
    public void setEnforceWhitelist(boolean var1) {
        super.setEnforceWhitelist(var1);
        this.s().a("white-list", Boolean.valueOf(var1));
        this.s().a();
    }

    @Override
    public void addOp(String var1) {
        super.addOp(var1);
        this.u();
    }

    @Override
    public void removeOp(String var1) {
        super.removeOp(var1);
        this.u();
    }

    @Override
    public void removeFromWhitelist(String var1) {
        super.removeFromWhitelist(var1);
        this.w();
    }

    @Override
    public void addToWhitelist(String var1) {
        super.addToWhitelist(var1);
        this.w();
    }

    @Override
    public void reloadWhitelist() {
        this.v();
    }

    private void t() {
        try {
            this.getOps().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.e));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.getOps().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            LOGGER.warn("Failed to load operators list: " + var3);
        }
    }

    private void u() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.e, false));

            for (String var3 : this.getOps()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            LOGGER.warn("Failed to save operators list: " + var4);
        }
    }

    private void v() {
        try {
            this.getWhitelist().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.f));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.getWhitelist().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            LOGGER.warn("Failed to load white-list: " + var3);
        }
    }

    private void w() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.f, false));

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
        return !this.n() || this.isOp(var1) || this.getWhitelist().contains(var1);
    }

    public C_75791876 s() {
        return (C_75791876)super.getServer();
    }
}

