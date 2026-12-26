package commands;

import com.automationanywhere.botcommand.commands.ExtractNamedRegexGroup;

import com.automationanywhere.botcommand.data.Value;
import com.automationanywhere.botcommand.data.impl.ListValue;
import com.automationanywhere.botcommand.data.impl.StringValue;
import com.automationanywhere.botcommand.exception.BotCommandException;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Test_ExtractNamedRegexGroup {

    private ExtractNamedRegexGroup command;

    @BeforeClass
    public void setUp() {
        command = new ExtractNamedRegexGroup();
    }

    @Test
    public void testMultipleMatches() {
        String input = "John-25 Jane-30";
        String pattern = "(?<name>\\w+)-(?<age>\\d+)";
        String groupName = "name";

        ListValue result = command.action(input, pattern, groupName, true);
        List<Value> values = result.get();

        Assert.assertEquals(values.size(), 2);
        Assert.assertEquals(((StringValue) values.get(0)).get(), "John");
        Assert.assertEquals(((StringValue) values.get(1)).get(), "Jane");
    }

    @Test
    public void testSingleMatch() {
        String input = "John-25";
        String pattern = "(?<name>\\w+)-(?<age>\\d+)";
        String groupName = "name";

        ListValue result = command.action(input, pattern, groupName, true);
        List<Value> values = result.get();

        Assert.assertEquals(values.size(), 1);
        Assert.assertEquals(((StringValue) values.get(0)).get(), "John");
    }

    @Test
    public void testNoMatch() {
        String input = "No valid data";
        String pattern = "(?<name>\\w+)-(?<age>\\d+)";
        String groupName = "name";

        ListValue result = command.action(input, pattern, groupName, true);
        List<Value> values = result.get();

        Assert.assertTrue(values.isEmpty());
    }

    @Test
    public void testCaseInsensitiveMatch() {
        String input = "john-25";
        String pattern = "(?<name>JOHN)-(?<age>\\d+)";
        String groupName = "name";

        ListValue result = command.action(input, pattern, groupName, false);
        List<Value> values = result.get();

        Assert.assertEquals(values.size(), 1);
        Assert.assertEquals(((StringValue) values.get(0)).get(), "john");
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Invalid regex pattern: .*")
    public void testInvalidRegex() {
        String input = "John-25";
        String pattern = "(?<name>\\w+-"; // invalid regex
        String groupName = "name";

        command.action(input, pattern, groupName, true);
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Group name 'invalidGroup' does not exist in the pattern\\.")
    public void testInvalidGroupName() {
        String input = "John-25";
        String pattern = "(?<name>\\w+)-(?<age>\\d+)";
        String groupName = "invalidGroup";

        command.action(input, pattern, groupName, true);
    }

    @Test
    public void testNullInputs() {
        ListValue result = command.action(null, null, null, true);
        List<Value> values = result.get();

        Assert.assertTrue(values.isEmpty());
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Group name 'invalidGroup' does not exist in the pattern\\.")
    public void testInvalidGroupNameWithoutMatch() {
        command.action("No valid data", "(?<name>\\w+)-(?<age>\\d+)", "invalidGroup", true);
    }

    @Test
    public void testGroupIsFoundWhenPatternChangesItsOwnFlags() {
        // (?x) makes # start a comment, but only for the part of the pattern after it
        assertExtracted(command.action("a#b", "a#(?<g>b)(?x)", "g", true), "b");
    }

    @Test
    public void testGroupThatTookNoPartIsSkipped() {
        assertExtracted(command.action("a1 b a2", "a(?<digit>\\d)|b", "digit", true), "1", "2");
    }

    @Test
    public void testEmptyCaptureIsKept() {
        assertExtracted(command.action("a1 a a2", "a(?<digit>\\d?)", "digit", true), "1", "", "2");
    }

    @Test
    public void testMissingMatchCaseIgnoresCase() {
        assertExtracted(command.action("john-25", "(?<name>JOHN)", "name", null), "john");
    }

    @Test
    public void testAccentedLettersIgnoreCase() {
        assertExtracted(command.action("JO\u00C3O", "(?<name>jo\u00E3o)", "name", false), "JO\u00C3O");
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Regex pattern is empty\\.")
    public void testEmptyPattern() {
        command.action("John-25", "", "name", true);
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "The regex pattern repeats a group too many times.*")
    public void testStackOverflow() {
        command.action("a".repeat(1_000_000), "(?<g>a|b)*c", "g", true);
    }

    private static void assertExtracted(ListValue<String> result, String... expected) {
        List<String> actual = new ArrayList<>();
        for (Value value : result.get()) {
            actual.add(((StringValue) value).get());
        }
        Assert.assertEquals(actual, Arrays.asList(expected));
    }
}
