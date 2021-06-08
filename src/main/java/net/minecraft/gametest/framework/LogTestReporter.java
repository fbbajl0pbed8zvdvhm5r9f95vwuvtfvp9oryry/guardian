package net.minecraft.gametest.framework;

import net.minecraft.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogTestReporter implements TestReporter {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public void onTestFailed(GameTestInfo testInfo) {
        if (testInfo.isRequired()) {
            LOGGER.error("{} failed! {}", testInfo.getTestName(), Util.describeError(testInfo.getError()));
        } else {
            LOGGER.warn("(optional) {} failed. {}", testInfo.getTestName(), Util.describeError(testInfo.getError()));
        }
    }

    @Override
    public void onTestSuccess(GameTestInfo testInfo) {
    }
}

