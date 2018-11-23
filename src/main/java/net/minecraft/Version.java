package net.minecraft;

import java.util.Date;

public interface Version {
    String getId();

    String getName();

    String getReleaseTarget();

    int getWorldVersion();

    int getProtocolVersion();

    int getPackVersion();

    Date getBuildTime();

    boolean isStable();
}

