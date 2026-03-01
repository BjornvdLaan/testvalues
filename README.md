# TestValues: Stop bugging John Doe!

We put a lot of effort into our unit tests. We cover functionality, edge cases, and failure modes.
But we rarely put the same effort into the *values* we test with.

Our user is always called John Doe.  
He always visits www.example.com.  
His phone number is 123456, and somehow that is also his apartment number.
Strings, integers and other data types have a huge number of possible values. So why do we keep using the same values?
Check out this unit test:

```java
public class MealOrderServiceTest {
    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal tomatoSoup = new Meal("Tomato Soup", 100);
        Person person = new Person("John", "Doe", 30);

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(tomatoSoup, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

This test only proves the code works for one specific person ordering one specific meal.
What if the meal name is empty? What if the price is negative? What if the person's age is 100?
Strings, integers, and other data types have an enormous range of possible values.
Yet our tests almost always use the same small, familiar set.
If we only ever test with one combination of values, how confident can we be that our code works for *all* inputs?

**TestValues** is a testing utility that generates different values on every test run.
Instead of picking specific inputs, you define constraints and TestValues produces valid instances.
This applies gentle evolutionary pressure to your tests, each run slightly changes the environment and helps reveal hidden assumptions.
Your tests are decoupled from concrete values, making both your test suite and production code more robust.

```java
public class MealOrderServiceTest {
    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal meal = TestValues.anyOf(Meal.class);
        Person person = TestValues.anyOf(Person.class);

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(meal, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

By using new values on every test run, we prove that this functionality works for *everyone*, not just John Doe.

## Quick Start

### Built-in Types

TestValues provides generators for common types out of the box:
```java
// Primitives and wrappers
String name = TestValues.anyOf(String.class);
int age = TestValues.anyOf(int.class);
Integer count = TestValues.anyOf(Integer.class);
boolean active = TestValues.anyOf(boolean.class);
UUID id = TestValues.anyOf(UUID.class);

// Date/Time
LocalDate date = TestValues.anyOf(LocalDate.class);
LocalDateTime timestamp = TestValues.anyOf(LocalDateTime.class);
Instant instant = TestValues.anyOf(Instant.class);

// Collections
List names = TestValues.anyListOf(5, 10, String.class);
Set numbers = TestValues.anySetOf(3, 7, Integer.class);
Map scores = TestValues.anyMapOf(10, String.class, Integer.class);

// Pick from options
String status = TestValues.anyOfThese("PENDING", "ACTIVE", "COMPLETED");
String color = TestValues.anyFrom(Arrays.asList("red", "green", "blue"));

// Nullable values (10% chance of null)
String optional = TestValues.anyNullableOf(String.class, 0.1);
```

### Custom Types with Contexts

For your own classes, use `TestValuesContext` to register custom generators:
```java
public class MealOrderServiceTest {
    private static final TestValuesContext context = TestValues.builderWithDefaults()
        .register(Meal.class, () -> new Meal(
            TestString.anyString(10),
            TestNumber.anyInt(10, 100)
        ))
        .register(Person.class, () -> new Person(
            TestString.anyString(8),
            TestString.anyString(8),
            TestNumber.anyInt(18, 100)
        ))
        .build();

    @Test
    void testMealOrderCanBePlaced() {
        // given
        Meal meal = context.anyOf(Meal.class);
        Person person = context.anyOf(Person.class);

        // when
        MealOrderService service = new MealOrderService();
        Order order = service.placeOrder(meal, person);

        // then
        assertThat(order.isPlaced()).isTrue();
    }
}
```

### Fine-Grained Control with Standalone Generators

For more control over generated values, use the standalone generator classes:
```java
// Strings with constraints
String email = TestString.anyEmail();
String domain = TestString.anyDomain();
String url = TestString.anyUrl();
String phone = TestString.anyPhoneNumber();
String ip = TestString.anyIpAddress();

String custom = TestString.stringWith()
    .minLength(5)
    .maxLength(20)
    .prefix("user_")
    .alphanumeric()
    .get();

// Numbers with ranges
int age = TestNumber.anyInt(18, 65);
long id = TestNumber.anyLong(1000L, 9999L);
double price = TestNumber.anyDouble(0.01, 999.99);

// Dates with constraints
LocalDate birthday = TestDateTime.anyLocalDateBetween(
    LocalDate.of(1950, 1, 1),
    LocalDate.of(2005, 12, 31)
);

// Enums
Status status = TestEnum.anyEnum(Status.class);
```

## Hierarchical Contexts

TestValues supports hierarchical contexts for organizational layering—define company-wide generators, extend them for specific domains, and override them for individual teams:
```java
// Company-wide context
TestValuesContext companyContext = TestValuesContext.builder()
    .register(CompanyId.class, () -> new CompanyId(TestString.anyUuid()))
    .register(Money.class, () -> new Money(
        TestNumber.anyDouble(0, 1000000),
        Currency.getInstance("USD")
    ))
    .build();

// Domain-specific context (extends company context)
TestValuesContext orderContext = TestValuesContext.builder()
    .withParent(companyContext)
    .register(OrderId.class, () -> new OrderId(TestString.anyUuid()))
    .register(Customer.class, () -> new Customer(
        TestString.anyString(10),
        TestString.anyEmail()
    ))
    .build();

// Team-specific context (extends domain context)
TestValuesContext teamContext = orderContext.childBuilder()
    .register(ShippingAddress.class, () -> new ShippingAddress(
        TestString.anyString(15),
        TestString.anyString(10),
        TestString.stringWith().exactLength(5).numeric().get()
    ))
    .build();

// Child contexts inherit parent generators
Customer customer = teamContext.anyOf(Customer.class);  // From orderContext
Money total = teamContext.anyOf(Money.class);           // From companyContext
ShippingAddress address = teamContext.anyOf(ShippingAddress.class);  // From teamContext
```

Child contexts can override parent generators:
```java
TestValuesContext testContext = companyContext.childBuilder()
    .register(Money.class, () -> new Money(0.01, Currency.getInstance("USD")))  // Override with minimal amount
    .build();
```

## Advanced Patterns

### Shared Test Context

Create a shared context for your entire test suite:
```java
public class TestContext {
    public static final TestValuesContext DEFAULT = TestValues.builderWithDefaults()
        .register(User.class, () -> new User(
            TestString.anyEmail(),
            TestString.stringWith().minLength(8).get(),
            TestNumber.anyInt(18, 100)
        ))
        .register(Product.class, () -> new Product(
            TestString.anyUuid(),
            TestString.anyString(20),
            TestNumber.anyDouble(1.0, 1000.0)
        ))
        .build();
}

// In your tests
public class UserServiceTest {
    @Test
    void testUserCreation() {
        User user = TestContext.DEFAULT.anyOf(User.class);
        // ...
    }
}
```

### Builder Pattern for Complex Objects

For objects with many fields, consider a builder:
```java
public class OrderTestBuilder {
    private final TestValuesContext context;
    private Customer customer;
    private List lines;
    private ShippingAddress address;
    
    public OrderTestBuilder(TestValuesContext context) {
        this.context = context;
        // Set defaults
        this.customer = context.anyOf(Customer.class);
        this.lines = context.anyListOf(List.class, OrderLine.class, 1, 5);
        this.address = context.anyOf(ShippingAddress.class);
    }
    
    public OrderTestBuilder withCustomer(Customer customer) {
        this.customer = customer;
        return this;
    }
    
    public OrderTestBuilder withLines(List lines) {
        this.lines = lines;
        return this;
    }
    
    public Order build() {
        return new Order(customer, lines, address);
    }
}

// Usage
@Test
void testLargeOrder() {
    Order order = new OrderTestBuilder(context)
        .withLines(context.anyListOf(List.class, OrderLine.class, 20, 50))
        .build();
    
    // ...
}
```

### Testing Edge Cases

Combine randomized values with specific edge cases:
```java
@Test
void testEmptyCart() {
    Customer customer = context.anyOf(Customer.class);  // Random customer
    List emptyLines = Collections.emptyList();  // Specific edge case
    
    assertThatThrownBy(() -> new Order(customer, emptyLines))
        .isInstanceOf(IllegalArgumentException.class);
}

@Test
void testMinorCustomer() {
    Customer minor = new Customer(
        TestString.anyEmail(),
        TestNumber.anyInt(1, 17)  // Specific range for edge case
    );
    
    assertThatThrownBy(() -> orderService.createOrder(minor))
        .isInstanceOf(UnderageException.class);
}
```

## Philosophy: Why No Seeding?

TestValues intentionally does not support seeding for deterministic test data.

Deterministic test data can create a false sense of security. When the same values are used on every run, hidden assumptions often go unnoticed. A test might pass simply because it was written with specific values in mind, not because the code is actually robust.

By allowing values to change between test runs, TestValues encourages you to write tests that are resilient to a wide range of inputs, not just a single, carefully chosen example.

**If a test fails with certain random values, that's valuable feedback!** It reveals an edge case your code doesn't handle, or an assumption in your test that shouldn't be there.

## Installation

**Gradle**
```gradle
testImplementation 'io.github.bjornvdlaan:testvalues:<version>'
```

**Maven**
```xml
<dependency>
    <groupId>io.github.bjornvdlaan</groupId>
    <artifactId>testvalues</artifactId>
    <version>VERSION</version>
    <scope>test</scope>
</dependency>
```

