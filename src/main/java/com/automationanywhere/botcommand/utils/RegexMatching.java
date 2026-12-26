package com.automationanywhere.botcommand.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.automationanywhere.botcommand.exception.BotCommandException;

/**
 * Rules shared by every regex action in this package.
 *
 * Problems the bot developer can fix are thrown as BotCommandException, because the
 * Bot Agent shows any other exception as "An unexpected error occurred".
 */
public final class RegexMatching {

    private static final long TIME_LIMIT_SECONDS = 60;

    private RegexMatching() {
    }

    /**
     * Compiles the pattern. Case is ignored unless matchCase is true, so a missing value
     * behaves like the unticked "Match case" checkbox.
     */
    public static Pattern compile(String pattern, Boolean matchCase) {
        // @NotEmpty only rejects null, and an empty pattern would match every input
        if (pattern.isEmpty()) {
            throw new BotCommandException("Regex pattern is empty.");
        }

        // UNICODE_CASE is needed to ignore case outside A-Z, for example in accented letters
        int flags = Boolean.TRUE.equals(matchCase) ? 0 : Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

        try {
            return Pattern.compile(pattern, flags);
        } catch (PatternSyntaxException e) {
            throw new BotCommandException(
                    "Invalid regex pattern: '" + pattern + "'. Error: " + e.getMessage(), e
            );
        }
    }

    /**
     * Fails if the pattern does not define the named group, whether or not the input matches.
     */
    public static void requireGroup(String pattern, String groupName, Boolean matchCase) {
        // Matcher.group only checks the name after a match, and the empty first alternative always matches
        Matcher probe = compile("|" + pattern, matchCase).matcher("");
        probe.find();

        try {
            probe.group(groupName);
        } catch (IllegalArgumentException e) {
            throw new BotCommandException(
                    "Group name '" + groupName + "' does not exist in the pattern.", e
            );
        }
    }

    /**
     * Returns a matcher that stops with an error if working through the input takes too long.
     */
    public static Matcher matcher(Pattern pattern, String input) {
        return pattern.matcher(new TimeLimitedText(input, TIME_LIMIT_SECONDS));
    }

    /**
     * The error for a StackOverflowError raised while matching. The cause is left out because
     * its trace is only a thousand lines of regex engine internals.
     */
    public static BotCommandException tooMuchRepetition() {
        return new BotCommandException(
                "The regex pattern repeats a group too many times for this input."
                        + " Avoid repeating a group for each character:"
                        + " for example, use [\\s\\S]* instead of (.|\\n)*."
        );
    }
}
