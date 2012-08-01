package net.minecraft.server;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class BanEntry {
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    public static Logger field_2687 = Logger.getLogger("Minecraft");
    private final String username;
    private Date creationDate = new Date();
    private String source = "(Unknown)";
    private Date expiryDate = null;
    private String reason = "Banned by an operator.";

    public BanEntry(String var1) {
        this.username = var1;
    }

    public String getUsername() {
        return this.username;
    }

    public Date getCreationDate() {
        return this.creationDate;
    }

    public void setCreationDate(Date var1) {
        this.creationDate = var1 != null ? var1 : new Date();
    }

    public String getSource() {
        return this.source;
    }

    public void setSource(String var1) {
        this.source = var1;
    }

    public Date getExpiryDate() {
        return this.expiryDate;
    }

    public void setExpiryDate(Date var1) {
        this.expiryDate = var1;
    }

    public boolean method_1961() {
        return this.expiryDate == null ? false : this.expiryDate.before(new Date());
    }

    public String getReason() {
        return this.reason;
    }

    public void setReason(String var1) {
        this.reason = var1;
    }

    public String write() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this.getUsername());
        var1.append("|");
        var1.append(DATE_FORMAT.format(this.getCreationDate()));
        var1.append("|");
        var1.append(this.getSource());
        var1.append("|");
        var1.append(this.getExpiryDate() == null ? "Forever" : DATE_FORMAT.format(this.getExpiryDate()));
        var1.append("|");
        var1.append(this.getReason());
        return var1.toString();
    }

    public static BanEntry read(String var0) {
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
            var2.setCreationDate(DATE_FORMAT.parse(var1[var3].trim()));
        } catch (ParseException var6) {
            field_2687.log(Level.WARNING, "Could not read creation date format for ban entry '" + var2.getUsername() + "' (was: '" + var1[var3] + "')", var6);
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
                var2.setExpiryDate(DATE_FORMAT.parse(var4));
            }
        } catch (ParseException var5) {
            field_2687.log(Level.WARNING, "Could not read expiry date format for ban entry '" + var2.getUsername() + "' (was: '" + var1[var3] + "')", var5);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.setReason(var1[var3].trim());
        return var2;
    }
}

