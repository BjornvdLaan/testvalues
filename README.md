# TestValues: stop bugging John Doe!

We put a lot of effort into our unit tests. We cover functionality, edge cases, and failure modes.
But we rarely put the same effort into the *values* we test with.

Our user is always called John Doe.  
He always visits www.example.com.  
His phone number is 123456, and somehow that is also his apartment number. Check out this unit test:

```java
public class MealOrderServiceTest {
    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal tomatoSoup = new Meal("Tomato Soup", 100);
        Person person = new Person("John", "Doe");

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(tomatoSoup, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

Strings, integers, and other data types have an enormous range of possible values.
Yet our tests almost always use the same small, familiar set.
If we only ever test with one combination of values, how confident can we be that our code works for *all* inputs?

**TestValues helps you decouple your tests from fixed test data**, making your test suite more robust, expressive, and resistant to hidden assumptions. 
This testing utility gives you new values on every test run, replacing concrete values in your tests.
Instead of picking specific inputs, you define constraints and TestValues produces a valid instance.
Randomized values apply gentle evolutionary pressure. Each test run slightly changes the environment and helps reveal hidden assumptions.
This decouples your tests from concrete values and makes both your test suite and production code more robust.

By using new values on every test run, we show that this functionality does not only work for John Doe.

```java
public class MealOrderServiceTest {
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
        Order order = service.placeOrder(tomatoSoup, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

TestValues provides the primary data types and common collections out of the box.
You can create test values for your own classes by composing existing ones. 
Think of it as lego bricks for test data.

```java
public class MealOrderServiceTest {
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
```

## Can I use a seed to generate the same values between test runs?
No. TestValues does not support seeding, and this is intentional.

Deterministic test data can create a false sense of security.
When the same values are used on every run, hidden assumptions often go unnoticed.
By allowing values to change between test runs, TestValues encourages tests that are resilient to a wide range of inputs,
not just a single, carefully chosen example.
