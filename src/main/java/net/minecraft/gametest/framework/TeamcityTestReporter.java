package net.minecraft.gametest.framework;

import com.google.common.escape.Escaper;
import com.google.common.escape.Escapers;
import net.minecraft.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TeamcityTestReporter implements TestReporter {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Escaper ESCAPER = Escapers.builder().addEscape('\'', "|'").addEscape('\n', "|n").addEscape('\r', "|r").addEscape('|', "||").addEscape('[', "|[").addEscape(']', "|]").build();

    public void onTestFailed(GameTestInfo gameTestInfo) {
        String string = ESCAPER.escape(gameTestInfo.getTestName());
        String string2 = ESCAPER.escape(gameTestInfo.getError().getMessage());
        String string3 = ESCAPER.escape(Util.describeError(gameTestInfo.getError()));
        LOGGER.info((String)"##teamcity[testStarted name='{}']", (Object)string);
        if (gameTestInfo.isRequired()) {
            LOGGER.info((String)"##teamcity[testFailed name='{}' message='{}' details='{}']", (Object)string, string2, string3);
        } else {
            LOGGER.info((String)"##teamcity[testIgnored name='{}' message='{}' details='{}']", (Object)string, string2, string3);
        }

        LOGGER.info((String)"##teamcity[testFinished name='{}' duration='{}']", (Object)string, (Object)gameTestInfo.getRunTime());
    }

    public void onTestSuccess(GameTestInfo gameTestInfo) {
        String string = ESCAPER.escape(gameTestInfo.getTestName());
        LOGGER.info((String)"##teamcity[testStarted name='{}']", (Object)string);
        LOGGER.info((String)"##teamcity[testFinished name='{}' duration='{}']", (Object)string, (Object)gameTestInfo.getRunTime());
    }
}

