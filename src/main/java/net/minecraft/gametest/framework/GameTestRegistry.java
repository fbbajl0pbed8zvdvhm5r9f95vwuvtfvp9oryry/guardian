package net.minecraft.gametest.framework;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;

public class GameTestRegistry {
    private static final Collection<TestFunction> testFunctions = Lists.newArrayList();
    private static final Set<String> testClassNames = Sets.newHashSet();
    private static final Map<String, Consumer<ServerLevel>> beforeBatchFunctions = Maps.newHashMap();
    private static final Collection<TestFunction> lastFailedTests = Sets.newHashSet();

    public static Collection<TestFunction> getTestFunctionsForClassName(String className) {
        return testFunctions.stream().filter(testFunction -> isTestFunctionPartOfClass(testFunction, className)).collect(Collectors.toList());
    }

    public static Collection<TestFunction> getAllTestFunctions() {
        return testFunctions;
    }

    public static Collection<String> getAllTestClassNames() {
        return testClassNames;
    }

    public static boolean isTestClass(String className) {
        return testClassNames.contains(className);
    }

    @Nullable
    public static Consumer<ServerLevel> getBeforeBatchFunction(String functionName) {
        return beforeBatchFunctions.get(functionName);
    }

    public static Optional<TestFunction> findTestFunction(String testName) {
        return getAllTestFunctions().stream().filter(testFunction -> testFunction.getTestName().equalsIgnoreCase(testName)).findFirst();
    }

    public static TestFunction getTestFunction(String testName) {
        Optional<TestFunction> optional = findTestFunction(testName);
        if (!optional.isPresent()) {
            throw new IllegalArgumentException("Can't find the test function for " + testName);
        } else {
            return optional.get();
        }
    }

    private static boolean isTestFunctionPartOfClass(TestFunction testFunction, String className) {
        return testFunction.getTestName().toLowerCase().startsWith(className.toLowerCase() + ".");
    }

    public static Collection<TestFunction> getLastFailedTests() {
        return lastFailedTests;
    }

    public static void rememberFailedTest(TestFunction testFunction) {
        lastFailedTests.add(testFunction);
    }

    public static void forgetFailedTests() {
        lastFailedTests.clear();
    }
}

