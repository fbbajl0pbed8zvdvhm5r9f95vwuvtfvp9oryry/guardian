package com.mojang.realmsclient.gui.task;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public interface RepeatedDelayStrategy {
    RepeatedDelayStrategy CONSTANT = new RepeatedDelayStrategy() {
        public long delayCyclesAfterSuccess() {
            return 1L;
        }

        public long delayCyclesAfterFailure() {
            return 1L;
        }
    };

    long delayCyclesAfterSuccess();

    long delayCyclesAfterFailure();

    static RepeatedDelayStrategy exponentialBackoff(final int i) {
        return new RepeatedDelayStrategy() {
            private static final Logger LOGGER = LogUtils.getLogger();
            private int failureCount;

            public long delayCyclesAfterSuccess() {
                this.failureCount = 0;
                return 1L;
            }

            public long delayCyclesAfterFailure() {
                ++this.failureCount;
                long l = Math.min(1L << this.failureCount, (long)i);
                LOGGER.debug((String)"Skipping for {} extra cycles", (Object)l);
                return l;
            }
        };
    }
}

