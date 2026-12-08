package com.wiredworld.gametest;

//? if >=26.1 {

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.function.Consumer;

/** mc/26.3 GameTest registration via the registry based API (no @GameTestHolder anymore). */
public final class GameTestSupport263 {

    private GameTestSupport263() {
    }

    public static void registerFunction(RegisterEvent event, String name, Consumer<GameTestHelper> fn) {
        if (event.getRegistryKey().equals(Registries.TEST_FUNCTION)) {
            event.register(Registries.TEST_FUNCTION, Identifier.fromNamespaceAndPath("wiredworld", name), () -> fn);
        }
    }

    public static void registerTest(RegisterGameTestsEvent event, String name, Consumer<GameTestHelper> fn) {
        Identifier testId = Identifier.fromNamespaceAndPath("wiredworld", name);
        Identifier fnId = Identifier.fromNamespaceAndPath("wiredworld", name);
        ResourceKey<Consumer<GameTestHelper>> fnKey = ResourceKey.create(Registries.TEST_FUNCTION, fnId);
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(
                Identifier.fromNamespaceAndPath("wiredworld", "env_" + name),
                new TestEnvironmentDefinition.AllOf(List.of()));
        event.registerTest(testId,
                data -> new FunctionGameTestInstance(fnKey, data),
                new TestData<>(env, Identifier.fromNamespaceAndPath("wiredworld", "empty3x3x3"), 100, 0, true));
    }
}
//? }
