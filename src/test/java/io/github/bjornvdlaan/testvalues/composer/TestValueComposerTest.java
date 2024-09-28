package io.github.bjornvdlaan.testvalues.composer;

import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.value.TestValues;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TestValueComposerTest {
    @Test
    void testComposeTwoTestValues() {
        TestValue<DollarAmount> dollarTestValue =
                TestValueComposer.compose(
                        TestValues.integerBetween(0, 10),
                        TestValues.integerBetween(2, 12),
                        (a, b) -> new DollarAmount(a.get() + b.get(), b.get() + a.get())
                );

        DollarAmount firstAmount = dollarTestValue.get();
        DollarAmount secondAmount = dollarTestValue.get();

        assertThat(firstAmount).isInstanceOf(DollarAmount.class);
        assertThat(secondAmount).isInstanceOf(DollarAmount.class);

        assertThat(firstAmount).isNotSameAs(secondAmount);
    }

    @Test
    void testComposeMultiLevelTestValue() {
        TestValue<DollarAmount> firstDollarTestValue =
                TestValueComposer.compose(
                        TestValues.integer(),
                        TestValues.integer(),
                        (a, b) -> new DollarAmount(a.get() + b.get(), b.get() + a.get())
                );
        TestValue<DollarAmount> secondDollarTestValue =
                TestValueComposer.compose(
                        TestValues.integer(),
                        TestValues.integer(),
                        (a, b) -> new DollarAmount(b.get(), a.get())
                );

        TestValue<SuperDollar> superDollarTestValue =
                TestValueComposer.compose(firstDollarTestValue, secondDollarTestValue,
                        (a, b) -> new SuperDollar(a.get(), b.get())
                );

        SuperDollar firstSuperDollar = superDollarTestValue.get();
        SuperDollar secondSuperDollar = superDollarTestValue.get();

        assertThat(firstSuperDollar).isInstanceOf(SuperDollar.class);
        assertThat(secondSuperDollar).isInstanceOf(SuperDollar.class);

        assertThat(firstSuperDollar).isNotSameAs(secondSuperDollar);
    }

    private record DollarAmount(int dollars, int cents) {
    }

    private record SuperDollar(DollarAmount a, DollarAmount b) {
    }
}
