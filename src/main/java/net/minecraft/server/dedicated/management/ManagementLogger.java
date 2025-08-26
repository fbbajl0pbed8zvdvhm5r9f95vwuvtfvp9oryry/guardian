package net.minecraft.server.dedicated.management;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class ManagementLogger {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String LOG_PREFIX = "RPC Connection #{}: ";

    public void logAction(ManagementConnectionId remote, String action, Object... arguments) {
        if (arguments.length == 0) {
            LOGGER.info("RPC Connection #{}: " + action, remote.connectionId());
        } else {
            LOGGER.info("RPC Connection #{}: " + action, remote.connectionId(), arguments);
        }
    }
}

