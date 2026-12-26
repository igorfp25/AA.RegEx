package utils;

import com.automationanywhere.botcommand.exception.BotCommandException;
import com.automationanywhere.botcommand.utils.TimeLimitedText;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Test_TimeLimitedText {

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "Regex matching was stopped after 0 seconds\\..*")
    public void testMatchingStopsAfterTheLimit() {
        Pattern.compile("b").matcher(new TimeLimitedText("a".repeat(100_000), 0)).find();
    }

    @Test
    public void testMatchingWithinTheLimitIsUnaffected() {
        Matcher matcher = Pattern.compile("(?<last>b)$").matcher(new TimeLimitedText("a".repeat(100_000) + "b", 60));

        Assert.assertTrue(matcher.find());
        Assert.assertEquals(matcher.group("last"), "b");
    }
}
