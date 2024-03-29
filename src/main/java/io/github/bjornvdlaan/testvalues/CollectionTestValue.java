package io.github.bjornvdlaan.testvalues;

import java.util.Collection;

public abstract class TestCollection<T extends Collection<E>, E> implements TestValue<T> {
    protected TestValue<E> elementGenerator;

    public abstract T get();

    public void setConfiguration(TestValueConfiguration configuration) {
        this.elementGenerator.setConfiguration(configuration);
    }
}
