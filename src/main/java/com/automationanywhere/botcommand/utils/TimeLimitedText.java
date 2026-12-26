package com.automationanywhere.botcommand.utils;

import java.util.concurrent.TimeUnit;

import com.automationanywhere.botcommand.exception.BotCommandException;

/**
 * Text that stops being readable after a time limit.
 *
 * Java has no timeout for regex matching, and some patterns take practically forever on some
 * inputs. The regex engine reads its input through charAt, so failing there ends the match.
 * The limit covers the lifetime of the object, not each match.
 */
public final class TimeLimitedText implements CharSequence {

    private static final int READS_PER_CLOCK_CHECK = 1024;

    private final String text;
    private final long limitSeconds;
    private final long startNanos = System.nanoTime();
    private int reads;

    public TimeLimitedText(String text, long limitSeconds) {
        this.text = text;
        this.limitSeconds = limitSeconds;
    }

    @Override
    public char charAt(int index) {
        if (++reads == READS_PER_CLOCK_CHECK) {
            reads = 0;
            if (System.nanoTime() - startNanos > TimeUnit.SECONDS.toNanos(limitSeconds)) {
                throw new BotCommandException(
                        "Regex matching was stopped after " + limitSeconds + " seconds."
                                + " Simplify the pattern (nested repetition such as (a+)+ is a common cause)"
                                + " or use a shorter input."
                );
            }
        }
        return text.charAt(index);
    }

    @Override
    public int length() {
        return text.length();
    }

    @Override
    public CharSequence subSequence(int start, int end) {
        return text.substring(start, end);
    }

    @Override
    public String toString() {
        return text;
    }
}
