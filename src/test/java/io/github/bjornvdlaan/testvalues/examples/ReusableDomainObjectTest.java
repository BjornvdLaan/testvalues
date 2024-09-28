package io.github.bjornvdlaan.testvalues.examples;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.collection.TestCollections;
import io.github.bjornvdlaan.testvalues.composer.TestValueComposer;
import io.github.bjornvdlaan.testvalues.value.TestValues;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

final class ReusableDomainObjectTest {
    private record Meal(String name, int price) {}

    private record TestMeal(int minimumPrice, int maximumPrice) implements SingleTestValue<Meal> {
        @Override
        public Meal get() {
            return new Meal(
                    TestValues.string().onlyAlphabetic().get(),
                    TestValues.integerBetween(minimumPrice, maximumPrice).get());
        }

        public static TestMeal dailyDish() {
            return new TestMeal(3, 7);
        }

        public static TestMeal veryFancyMeal() {
                return new TestMeal(45, Integer.MAX_VALUE);
            }
        }

    @Test
    void test_reusable_meal_value() {
        Meal friedRice = new TestMeal(3, 6).get();
        Meal mashedPotato = TestMeal.dailyDish().get();
        Meal goldenHamburger = TestMeal.veryFancyMeal().get();

        assertThat(friedRice.price() + mashedPotato.price())
                .isLessThan(goldenHamburger.price());
    }

    @Test
    void test_reusable_meal_value_list() {
        List<Meal> threeCourseDinner = TestCollections.listOf(TestMeal.dailyDish()).ofSize(3).get();

        assertThat(threeCourseDinner).hasSize(3);
    }

    @Test
    void test_reusable_meal_value_with_composer() {
        Meal combinedMeal = TestValueComposer.compose(
                TestMeal.dailyDish(), TestMeal.dailyDish(),
                (a, b) -> new Meal("Melange of %s and %s".formatted(a.get().name, b.get().name()), a.maximumPrice() + b.maximumPrice())
        ).get();

        assertThat(combinedMeal.price()).isGreaterThan(5);
    }
}
