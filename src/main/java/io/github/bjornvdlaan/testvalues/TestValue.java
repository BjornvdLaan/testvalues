package io.github.bjornvdlaan.testvalues;

public interface TestValue<T> {
    T get();

    TestValue<T> withConfiguration(TestValueConfiguration configuration);
}
