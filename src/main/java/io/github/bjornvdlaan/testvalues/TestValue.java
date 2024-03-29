package io.github.bjornvdlaan.testvalues;

public interface TestValueGenerator<T> {
    T get();

    void setConfiguration(TestValueConfiguration configuration);
}
