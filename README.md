# TestValues: Stop bugging John Doe!
We put great effort into our unit tests, aiming to test as much functionality and edge cases as we can think of.
But we typically don't spend as much effort on the values we test with.
Our user is called John Doe, and he surfs to www.example.com. His phone number is 123456, and that is 
also his apartment number too. Strings, integers and other data types have a huge number 
of possible values. So why do we keep using the same values?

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

**TestValues** is a testing utility that gives you new values at every test run. It replaces all concrete values
in your test. Instead of picking concrete values, you define constraints. The name should use only alphabetic characters
and a person's age must be realistic.

By using a new value in our tests on every test run, we show that this functionality does not work for just John Doe.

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

The TestValues library gives you the primary data types out of the box. You can create test values for your own
classes by putting other test values together. It's like lego bricks.

```java
public class MealOrderServiceTest {
    /**
     * Helper method to create a new Group.
     */
    private static TestValue<Group> createGroup() {
        // Compose a Person test value from String and Integer.
        TestValue<Person> personTestValue =
                TestValueComposer.compose(
                        TestValues.string().onlyAlphabetic(),
                        TestValues.integerBetween(18, 102),
                        (name, age) -> new Person(name.get() + " " + name.get(), age.get())
                );

        // Then compose a List of Person test value from the Person test value.
        TestValue<List<Person>> personListTestValue = TestCollections.listOf(personTestValue).ofSize(5);

        // Also compose a Group test value using List of Person and String.
        TestValue<Group> groupTestValue =
                TestValueComposer.compose(
                        TestValues.string().onlyAlphanumeric(),
                        personListTestValue,
                        (groupName, members) -> new Group(groupName.get(), members.get())
                );

        // Create Group objects to be used in your tests
        return groupTestValue.get();
    }
}
```

You can also create a test value by implementing the `SingleTestValue` or `CollectionTestValue` interface to reuse
it across multiple test classes.

Decouple your tests from fixed test values today. For a more robust test suite!
