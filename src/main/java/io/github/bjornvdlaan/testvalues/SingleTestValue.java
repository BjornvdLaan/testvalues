package io.github.bjornvdlaan.testvalues;

public abstract class SingleTestValue<T> implements TestValue<T> {
    protected TestValueConfiguration configuration = TestValueConfiguration.defaultConfiguration();

    public abstract T get();

    public final SingleTestValue<T> withConfiguration(TestValueConfiguration configuration) {
        this.configuration = configuration;
        return this;
    }
}
