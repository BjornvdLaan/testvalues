package io.github.bjornvdlaan.testvalues;

public abstract class TestSingleValue<T> implements TestValue<T> {
    protected TestValueConfiguration configuration = TestValueConfiguration.getDefaultConfiguration();

    public abstract T get();

    public void setConfiguration(TestValueConfiguration configuration) {
        this.configuration = configuration;
    }
}
