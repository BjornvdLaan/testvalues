package io.github.bjornvdlaan.testvalues;

public interface TestValue<T> {
    /**
     * Gets a value based on the constraints of this test value.
     * This value can be different per invocation.
     *
     * @return a value based on the constraints of this test value.
     */
    T get();
}
