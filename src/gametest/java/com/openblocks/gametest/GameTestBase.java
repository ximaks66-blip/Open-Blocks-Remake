package com.openblocks.gametest;

import java.lang.reflect.Method;
import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.minecraft.gametest.framework.GameTestHelper;

/** Instantiates each non-static Fabric 26.1 GameTest method on its test class. */
public abstract class GameTestBase implements CustomTestMethodInvoker {
    @Override
    public final void invokeTestMethod(GameTestHelper helper, Method method) throws ReflectiveOperationException {
        method.invoke(this, helper);
    }
}
