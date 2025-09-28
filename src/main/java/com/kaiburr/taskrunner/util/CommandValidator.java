\
package com.kaiburr.taskrunner.util;

import java.util.regex.Pattern;

/**
 * Very simple command validator to disallow dangerous constructs.
 */
public class CommandValidator {
    private static final Pattern DANGEROUS = Pattern.compile("[;|&<>`$\\\]|\\n|\\r|\\$\\(|\\$\\{");

    public static boolean isSafe(String cmd) {
        if (cmd == null || cmd.trim().isEmpty()) return false;
        return !DANGEROUS.matcher(cmd).find();
    }
}
