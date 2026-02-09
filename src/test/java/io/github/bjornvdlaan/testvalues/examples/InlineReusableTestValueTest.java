package io.github.bjornvdlaan.testvalues.examples;

import io.github.bjornvdlaan.testvalues.TestValues;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class InlineReusableTestValueTest {
    @Test
    void test_inline_reusable_email() {
        Supplier<String> testEmails = TestValues::anyEmail;

        Pattern validEmailAddressRegex =
                Pattern.compile("^[A-Z0-9]+@[A-Z0-9]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
        assertThat(testEmails.get()).containsPattern(validEmailAddressRegex);
    }

    private record Person(String name, int age) {}

    private record Group(String groupName, List<Person> members) {}

    @Test
    void test_create_group() {
        // Compose a Person supplier from convenience methods.
        Supplier<Person> personSupplier = () ->
                new Person(TestValues.anyString(8) + " " + TestValues.anyString(8),
                        TestValues.anyInt(18, 102));

        // Generate a list of Person objects.
        List<Person> members = Stream.generate(personSupplier).limit(5).toList();

        // Compose a Group supplier using Person list and String.
        Supplier<Group> groupSupplier = () ->
                new Group(TestValues.anyString(10), Stream.generate(personSupplier).limit(5).toList());

        // Create Group objects to be used in your tests
        Group group = groupSupplier.get();

        assertThat(group.members()).hasSize(5);
    }
}
