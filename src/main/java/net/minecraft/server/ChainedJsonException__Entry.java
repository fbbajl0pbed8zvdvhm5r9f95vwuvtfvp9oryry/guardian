package net.minecraft.server;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class ChainedJsonException__Entry {
    private String fileName = null;
    private final List jsonKeys = Lists.newArrayList();

    private ChainedJsonException__Entry() {
    }

    private void addJsonKey(String var1) {
        this.jsonKeys.add(0, var1);
    }

    public String getJsonKeys() {
        return StringUtils.join(this.jsonKeys, "->");
    }

    @Override
    public String toString() {
        if (this.fileName != null) {
            return !this.jsonKeys.isEmpty() ? this.fileName + " " + this.getJsonKeys() : this.fileName;
        } else {
            return !this.jsonKeys.isEmpty() ? "(Unknown file) " + this.getJsonKeys() : "(Unknown file)";
        }
    }
}

