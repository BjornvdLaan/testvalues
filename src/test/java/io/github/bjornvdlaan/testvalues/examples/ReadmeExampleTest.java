package io.github.bjornvdlaan.testvalues.examples;

import io.github.bjornvdlaan.testvalues.TestValues;
import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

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
        Meal tomatoSoup = new Meal(TestValues.anyString(), TestValues.anyInt(10, 54));
        Person person = new Person(TestValues.anyString(), TestValues.anyInt(18, 102));

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(person, tomatoSoup);

        // then
        assertThat(order.isPlaced()).isTrue();
    }

    private static final Supplier<Meal> mealSupplier = () ->
            new Meal(TestValues.anyString(), TestValues.anyInt(10, 54));

    private static final Supplier<Person> personSupplier = () ->
            new Person(TestValues.anyString(), TestValues.anyInt(18, 102));

    @Test
    void testMealOrderCanBePlaced_testValueAsClass() {
        // given
        Meal starter = mealSupplier.get();
        Meal main = mealSupplier.get();
        Meal dessert = mealSupplier.get();
        Person person = personSupplier.get();

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(person, starter, main, dessert);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
