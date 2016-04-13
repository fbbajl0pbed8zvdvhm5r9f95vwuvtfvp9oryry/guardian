package net.minecraft.util.crash;

import java.util.concurrent.Callable;

public interface CrashReportDetail<V> extends Callable<V> {
}

