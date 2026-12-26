package conditional;

import com.automationanywhere.botcommand.conditional.RegexPartialMatchCondition;
import com.automationanywhere.botcommand.exception.BotCommandException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class Test_RegexPartialMatchCondition {

    private RegexPartialMatchCondition condition;

    @BeforeClass
    public void setup() {
        condition = new RegexPartialMatchCondition();
    }

    @Test
    public void testExactMatchCaseSensitive() {
        Boolean result = condition.validate("HelloWorld", "HelloWorld", true);
        Assert.assertTrue(result, "Expected exact match to succeed with case sensitivity");
    }

    @Test
    public void testPartialMatchCaseInsensitive() {
        Boolean result = condition.validate("HelloWorld", "helloworld", false);
        Assert.assertTrue(result, "Expected partial match to succeed ignoring case");
    }

    @Test
    public void testNoMatch() {
        Boolean result = condition.validate("HelloWorld", "ByeWorld", true);
        Assert.assertFalse(result, "Expected no match for different strings");
    }

    @Test
    public void testNullInput() {
        Boolean result = condition.validate(null, "pattern", true);
        Assert.assertFalse(result, "Expected false when input is null");
    }

    @Test
    public void testNullPattern() {
        Boolean result = condition.validate("input", null, true);
        Assert.assertFalse(result, "Expected false when pattern is null");
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Invalid regex pattern: '\\[invalid'\\. Error: .*")
    public void testInvalidRegex() {
        condition.validate("input", "[invalid", true);
    }

    @Test
    public void testMissingMatchCaseIgnoresCase() {
        // Same as the unticked "Match case" checkbox
        Boolean result = condition.validate("HelloWorld", "helloworld", null);
        Assert.assertTrue(result, "Expected case to be ignored when matchCase is missing");
    }

    @Test
    public void testMatchCaseRejectsDifferentCase() {
        Boolean result = condition.validate("HelloWorld", "helloworld", true);
        Assert.assertFalse(result, "Expected no match when only the case differs");
    }

    @Test
    public void testAccentedLettersIgnoreCase() {
        Assert.assertTrue(condition.validate("S\u00C3O PAULO", "s\u00E3o paulo", false));
        Assert.assertFalse(condition.validate("S\u00C3O PAULO", "s\u00E3o paulo", true));
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Regex pattern is empty\\.")
    public void testEmptyPattern() {
        condition.validate("input", "", true);
    }

    @Test
    public void testEmptyInput() {
        Assert.assertTrue(condition.validate("", "^$", true), "Expected an empty input to be matched normally");
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "The regex pattern repeats a group too many times.*")
    public void testStackOverflow() {
        condition.validate("a".repeat(1_000_000), "(a|b)*c", true);
    }

    @Test
    public void testValidRegexPartialMatch() {
        Boolean result = condition.validate("abc123xyz", "\\d{3}", true);
        Assert.assertTrue(result, "Expected regex to find three consecutive digits");
    }
}
