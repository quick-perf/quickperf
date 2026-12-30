/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

/**
 * Gives the same text to two statements that differ only by their comments, the size of their IN lists, or, except with
 * {@link #withValues}, their values.
 */
class NormalizedSql {

    private static final int NO_IN_LIST = -1;

    private final SqlTokens tokens;

    private final boolean keepValues;

    private final StringBuilder result;

    // Where the IN list that is being read starts in the result
    private int startOfInList = NO_IN_LIST;

    private int openParentheses;

    private NormalizedSql(String sql, boolean keepValues) {
        this.tokens = new SqlTokens(sql);
        this.keepValues = keepValues;
        this.result = new StringBuilder(sql.length());
    }

    static String of(String sql) {
        return new NormalizedSql(sql, false).normalize();
    }

    /** Keeps the values written in the SQL: two statements with other values cannot share a JDBC batch */
    static String withValues(String sql) {
        return new NormalizedSql(sql, true).normalize();
    }

    private String normalize() {
        while (tokens.next()) {
            if (tokens.isSpaceOrComment()) {
                tokens.appendTo(result);
            } else if (keepValues || !isTheSignOfAValue()) {
                boolean parameter = tokens.is('?') || (!keepValues && isAValue());
                followInList(parameter);
                if (parameter) {
                    result.append('?');
                } else {
                    tokens.appendTo(result);
                }
                shortenInListAtItsEnd();
            }
        }
        return result.toString().trim();
    }

    // "x = -5", but not "x = y - 5"
    private boolean isTheSignOfAValue() {
        char next = tokens.nextCharacter();
        return tokens.is('-') && ((next >= '0' && next <= '9') || next == '?') && isOneOf("(,=<>", lastCharacter());
    }

    private boolean isAValue() {
        return tokens.isTextOrNumber()
            // Only in a list of values: "set isbn = null" and "isbn is null" do not change
            || ((tokens.is("null") || tokens.is("true") || tokens.is("false"))
                && isOneOf("(,", lastCharacter()) && isOneOf(",)", tokens.nextCharacterAfterSpaces()));
    }

    private static boolean isOneOf(String characters, char character) {
        return characters.indexOf(character) != -1;
    }

    private char lastCharacter() {
        int last = result.length() - 1;
        if (last > 0 && result.charAt(last) == ' ') {
            last--;
        }
        return last >= 0 ? result.charAt(last) : ' ';
    }

    // An IN list contains only parameters: in (?, ?), or with composite ids: in ((?, ?), (?, ?))
    private void followInList(boolean parameter) {
        if (tokens.is("in")) {
            startOfInList = result.length();
            openParentheses = 0;
        } else if (tokens.is('(')) {
            openParentheses++;
        } else if (openParentheses == 0 || !(parameter || tokens.is(',') || tokens.is(')'))) {
            startOfInList = NO_IN_LIST;
        } else if (tokens.is(')')) {
            openParentheses--;
        }
    }

    private void shortenInListAtItsEnd() {
        if (startOfInList != NO_IN_LIST && tokens.is(')') && openParentheses == 0) {
            result.setLength(startOfInList);
            result.append("in (?...)");
            startOfInList = NO_IN_LIST;
        }
    }

}
