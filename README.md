# TestValues: Stop bugging John Doe!
We put great effort into our unit tests, aiming to test as much functionality and edge cases as we can think of.
However, we typically don't spend as much effort on the values we test with.
Our user is called John Doe, and he surfs to www.example.com. His phone number is 123456, and that is 
also his apartment number too. Strings, integers and other data types can have a practically infinite number 
of possible values. So why do we keep using the same values?

```java
public class MealOrderServiceTest {
    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal tomatoSoup = new Meal("Tomato Soup", 100, true);
        Person person = new Person("John Doe", "john@example.com", 25);

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(tomatoSoup, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

**TestValues** is a testing utility that gives you new values at every test run. It replaces all concrete values
in your test.

```java
public class MealOrderServiceTest {
    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal tomatoSoup = new Meal(TestString.get(), TestInteger.get(), TestBoolean.get());
        Person person = new Person(TestString.get(), TestString.get(), TestInteger.get());

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(tomatoSoup, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

Decouple your tests from fixed test values today. For a more robust test suite!
