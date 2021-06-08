package net.minecraft.gametest.framework;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import net.minecraft.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TeamcityTestReporter implements TestReporter {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Escaper ESCAPER = Escapers.builder()
        .addEscape('\'', "|'")
        .addEscape('\n', "|n")
        .addEscape('\r', "|r")
        .addEscape('|', "||")
        .addEscape('[', "|[")
        .addEscape(']', "|]")
        .build();

    @Override
    public void onTestFailed(GameTestInfo testInfo) {
        String string = ESCAPER.escape(testInfo.getTestName());
        String string2 = ESCAPER.escape(testInfo.getError().getMessage());
        String string3 = ESCAPER.escape(Util.describeError(testInfo.getError()));
        LOGGER.info("##teamcity[testStarted name='{}']", string);
        if (testInfo.isRequired()) {
            LOGGER.info("##teamcity[testFailed name='{}' message='{}' details='{}']", string, string2, string3);
        } else {
            LOGGER.info("##teamcity[testIgnored name='{}' message='{}' details='{}']", string, string2, string3);
        }

        LOGGER.info("##teamcity[testFinished name='{}' duration='{}']", string, testInfo.getRunTime());
    }

    @Override
    public void onTestSuccess(GameTestInfo testInfo) {
        String string = ESCAPER.escape(testInfo.getTestName());
        LOGGER.info("##teamcity[testStarted name='{}']", string);
        LOGGER.info("##teamcity[testFinished name='{}' duration='{}']", string, testInfo.getRunTime());
    }
}

