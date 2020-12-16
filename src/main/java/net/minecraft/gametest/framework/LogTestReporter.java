package net.minecraft.gametest.framework;

import net.minecraft.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogTestReporter implements TestReporter {
    private static final Logger LOGGER = LogManager.getLogger();

    public void onTestFailed(GameTestInfo gameTestInfo) {
        if (gameTestInfo.isRequired()) {
            LOGGER.error((String)"{} failed! {}", (Object)gameTestInfo.getTestName(), (Object)Util.describeError(gameTestInfo.getError()));
        } else {
            LOGGER.warn((String)"(optional) {} failed. {}", (Object)gameTestInfo.getTestName(), (Object)Util.describeError(gameTestInfo.getError()));
        }

    }

    public void onTestSuccess(GameTestInfo gameTestInfo) {
    }
}

