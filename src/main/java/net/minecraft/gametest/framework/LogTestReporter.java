package net.minecraft.gametest.framework;

import net.minecraft.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogTestReporter implements TestReporter {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public void onTestFailed(GameTestInfo testInfo) {
        if (testInfo.isRequired()) {
            LOGGER.error(testInfo.getTestName() + " failed! " + Util.describeError(testInfo.getError()));
        } else {
            LOGGER.warn("(optional) " + testInfo.getTestName() + " failed. " + Util.describeError(testInfo.getError()));
        }
    }
}

