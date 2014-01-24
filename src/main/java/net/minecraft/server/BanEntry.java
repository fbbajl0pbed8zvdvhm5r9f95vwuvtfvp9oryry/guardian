package net.minecraft.server;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BanEntry {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final String user;
    private Date startDate = new Date();
    private String source = "(Unknown)";
    private Date expirationDate;
    private String reason = "Banned by an operator.";

    public BanEntry(String var1) {
        this.user = var1;
    }

    public String getUser() {
        return this.user;
    }

    public Date getStartDate() {
        return this.startDate;
    }

    @Environment(EnvType.SERVER)
    public void setStartDate(Date var1) {
        this.startDate = var1 != null ? var1 : new Date();
    }

    public void setSource(String var1) {
        this.source = var1;
    }

    public String getSource() {
        return this.source;
    }

    public boolean hasExpired() {
        return this.expirationDate == null ? false : this.expirationDate.before(new Date());
    }

    public Date getExpirationDate() {
        return this.expirationDate;
    }

    @Environment(EnvType.SERVER)
    public void setExpirationDate(Date var1) {
        this.expirationDate = var1;
    }

    public void setReason(String var1) {
        this.reason = var1;
    }

    public String getReason() {
        return this.reason;
    }

    public String serialize() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this.getUser());
        var1.append("|");
        var1.append(DATE_FORMAT.format(this.getStartDate()));
        var1.append("|");
        var1.append(this.getSource());
        var1.append("|");
        var1.append(this.getExpirationDate() == null ? "Forever" : DATE_FORMAT.format(this.getExpirationDate()));
        var1.append("|");
        var1.append(this.getReason());
        return var1.toString();
    }

    @Environment(EnvType.SERVER)
    public static BanEntry deserialize(String var0) {
        if (var0.trim().length() < 2) {
            return null;
        }

        String[] var1 = var0.trim().split(Pattern.quote("|"), 5);
        BanEntry var2 = new BanEntry(var1[0].trim());
        int var3 = 0;
        if (var1.length <= ++var3) {
            return var2;
        }

        try {
            var2.setStartDate(DATE_FORMAT.parse(var1[var3].trim()));
        } catch (ParseException var6) {
            LOGGER.warn("Could not read creation date format for ban entry '" + var2.getUser() + "' (was: '" + var1[var3] + "')", var6);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.setSource(var1[var3].trim());
        if (var1.length <= ++var3) {
            return var2;
        }

        try {
            String var4 = var1[var3].trim();
            if (!var4.equalsIgnoreCase("Forever") && var4.length() > 0) {
                var2.setExpirationDate(DATE_FORMAT.parse(var4));
            }
        } catch (ParseException var5) {
            LOGGER.warn("Could not read expiry date format for ban entry '" + var2.getUser() + "' (was: '" + var1[var3] + "')", var5);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.setReason(var1[var3].trim());
        return var2;
    }
}

