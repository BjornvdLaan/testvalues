package io.github.bjornvdlaan.testvalues.examples;

import io.github.bjornvdlaan.testvalues.TestValue;
import io.github.bjornvdlaan.testvalues.collection.TestCollections;
import io.github.bjornvdlaan.testvalues.composer.TestValueComposer;
import io.github.bjornvdlaan.testvalues.value.TestValues;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

public class InlineReusableTestValueTest {
    @Test
    void test_inline_reusable_email() {
        TestValue<String> testEmails = () ->
                TestValues.string().onlyAlphanumeric().size(15).get()
                        + "@"+ TestValues.string().onlyAlphabetic().size(8).get()
                        + "." + TestValues.string().onlyAlphabetic().size(2).get();

        Pattern validEmailAddressRegex =
                Pattern.compile("^[A-Z0-9]+@[A-Z0-9]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
        assertThat(testEmails.get()).containsPattern(validEmailAddressRegex);
    }

    private record Person(String name, int age) {}

    private record Group(String groupName, List<Person> members) {}

    @Test
    void test_create_group() {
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
        Group group = groupTestValue.get();

        assertThat(group.members()).hasSize(5);
    }
}
