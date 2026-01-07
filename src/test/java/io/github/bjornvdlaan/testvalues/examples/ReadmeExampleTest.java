package io.github.bjornvdlaan.testvalues.examples;

import io.github.bjornvdlaan.testvalues.SingleTestValue;
import io.github.bjornvdlaan.testvalues.composer.TestValueComposer;
import io.github.bjornvdlaan.testvalues.value.TestValues;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ReadmeExampleTest {
    private record Meal(String name, int price) {}
    private record Person(String name, int age) {}
    private record Order(boolean isPlaced) {}

    private static class MealOrderService {
        Order placeOrder(Person personWhoOrders, Meal ...orderedMeal) {
            return new Order(true);
        }
    }

    @Test
    void testMealOrderCanBePlacedWithoutTestValues() {
        // given
        Meal tomatoSoup = new Meal("Tomato Soup", 100);
        Person person = new Person("John", 67);

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(person, tomatoSoup);

        // then
        assertThat(order.isPlaced()).isTrue();
    }

    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal tomatoSoup = new Meal(TestValues.string().get(), TestValues.integerBetween(10, 54).get());
        Person person = new Person(
                TestValues.string().onlyAlphabetic().get(),
                TestValues.integerBetween(18, 102).get()
        );

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(person, tomatoSoup);

        // then
        assertThat(order.isPlaced()).isTrue();
    }

    private static class MealTestValue implements SingleTestValue<Meal> {
        @Override
        public Meal get() {
            return new Meal(
                    TestValues.string().get(),
                    TestValues.integerBetween(10, 54).get()
            );
        }
    }

    private static class PersonTestValue implements SingleTestValue<Person> {
        @Override
        public Person get() {
            return new Person(
                    TestValues.string().onlyAlphabetic().get(),
                    TestValues.integerBetween(18, 102).get()
            );
        }
    }

    @Test
    void testMealOrderCanBePlaced_testValueAsClass() {
        // given
        Meal starter = new MealTestValue().get();
        Meal main = new MealTestValue().get();
        Meal dessert = new MealTestValue().get();
        Person person = new PersonTestValue().get();

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(person, starter, main, dessert);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
