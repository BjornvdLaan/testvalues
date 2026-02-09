package io.github.bjornvdlaan.testvalues.examples;

import io.github.bjornvdlaan.testvalues.TestValues;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

final class ReusableDomainObjectTest {
    private record Meal(String name, int price) {}

    private record TestMeal(int minimumPrice, int maximumPrice) implements Supplier<Meal> {
        @Override
        public Meal get() {
            return new Meal(
                    TestValues.anyString(),
                    TestValues.anyInt(minimumPrice, maximumPrice));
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
        List<Meal> threeCourseDinner = Stream.generate(TestMeal.dailyDish()).limit(3).toList();

        assertThat(threeCourseDinner).hasSize(3);
    }

    @Test
    void test_reusable_meal_value_with_composer() {
        Supplier<Meal> dailyDish = TestMeal.dailyDish();
        Meal combinedMeal = new Meal(
                "Melange of %s and %s".formatted(dailyDish.get().name(), dailyDish.get().name()),
                dailyDish.get().price() + dailyDish.get().price()
        );

        assertThat(combinedMeal.price()).isGreaterThan(5);
    }
}
