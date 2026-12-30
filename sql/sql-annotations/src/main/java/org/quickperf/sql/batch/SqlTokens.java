/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

/**
 * Reads a SQL text once, from left to right, one token at a time. So a quote in a comment does not start a text, and "--"
 * in a text does not start a comment.
 * <p>
 * It uses no regular expression, for speed: the SQL is read during the test, each time that a statement is sent.
 */
class SqlTokens {

    private enum Type { SPACE, COMMENT, TEXT, NUMBER, WORD, QUOTED_NAME, SYMBOL }

    private static final char NO_CHARACTER = '\0';

    private final String sql;

    // The current token is between these two positions
    private int start;

    private int end;

    private Type type;

    SqlTokens(String sql) {
        this(sql, 0);
    }

    private SqlTokens(String sql, int position) {
        this.sql = sql;
        this.start = position;
        this.end = position;
    }

    /** @return false at the end of the SQL */
    boolean next() {
        if (end == sql.length()) {
            return false;
        }
        start = end;
        readTypeAndEnd();
        return true;
    }

    private void readTypeAndEnd() {
        char first = characterAt(start);
        if (Character.isWhitespace(first)) {
            set(Type.SPACE, start + 1);
        } else if (isPartOfAWord(first)) {
            int endOfNumber = isDigit(first) ? endOfNumber() : start;
            boolean number = endOfNumber > start && !isPartOfAWord(characterAt(endOfNumber));
            set(number ? Type.NUMBER : Type.WORD, number ? endOfNumber : endOfWord());
        } else if (sql.startsWith("--", start)) {
            int endOfLine = sql.indexOf('\n', start);
            set(Type.COMMENT, endOfLine == -1 ? sql.length() : endOfLine);
        } else if (sql.startsWith("/*", start) && sql.indexOf("*/", start + 2) != -1) {
            set(Type.COMMENT, sql.indexOf("*/", start + 2) + 2);
        } else if (isAQuote(first) && sql.indexOf(first, start + 1) != -1) {
            set(first == '\'' ? Type.TEXT : Type.QUOTED_NAME, endOfQuotes(first));
        } else {
            // "??" is a PostgreSQL operator, and not two parameters
            set(Type.SYMBOL, sql.startsWith("??", start) ? start + 2 : start + 1);
        }
    }

    private void set(Type type, int end) {
        this.type = type;
        this.end = end;
    }

    // For example: 12, 9.99, 1.1E-7 or 0x1A2B
    private int endOfNumber() {
        if (sql.startsWith("0x", start)) {
            return endOfWord();
        }
        int position = endOfDigits(start);
        if (characterAt(position) == '.' && isDigit(characterAt(position + 1))) {
            position = endOfDigits(position + 1);
        }
        if (characterAt(position) == 'e' || characterAt(position) == 'E') {
            char sign = characterAt(position + 1);
            int exponent = sign == '-' || sign == '+' ? position + 2 : position + 1;
            if (isDigit(characterAt(exponent))) {
                position = endOfDigits(exponent);
            }
        }
        return position;
    }

    private int endOfDigits(int from) {
        int position = from;
        while (isDigit(characterAt(position))) {
            position++;
        }
        return position;
    }

    private int endOfWord() {
        int position = start;
        while (isPartOfAWord(characterAt(position))) {
            position++;
        }
        return position;
    }

    // A quote inside the quotes is doubled: 'O''Brien'
    private int endOfQuotes(char quote) {
        int position = start;
        while (characterAt(position) == quote && sql.indexOf(quote, position + 1) != -1) {
            position = sql.indexOf(quote, position + 1) + 1;
        }
        return position;
    }

    private char characterAt(int position) {
        return position < sql.length() ? sql.charAt(position) : NO_CHARACTER;
    }

    private static boolean isDigit(char character) {
        return character >= '0' && character <= '9';
    }

    private static boolean isPartOfAWord(char character) {
        // Outside ASCII, an accent or a part of an ideogram is not always a letter for Java
        return Character.isLetterOrDigit(character) || character == '_' || character == '$' || character > 127;
    }

    private static boolean isAQuote(char character) {
        return character == '\'' || character == '"' || character == '`';
    }

    private static boolean isPartOfAName(char character) {
        return isPartOfAWord(character) || "\"`[.#@".indexOf(character) != -1;
    }

    boolean isSpaceOrComment() {
        return type == Type.SPACE || type == Type.COMMENT;
    }

    boolean isTextOrNumber() {
        return type == Type.TEXT || type == Type.NUMBER;
    }

    boolean is(char symbol) {
        return type == Type.SYMBOL && end == start + 1 && sql.charAt(start) == symbol;
    }

    boolean is(String word) {
        return type == Type.WORD && isWrittenBetween(start, end, word);
    }

    boolean isTheName(String name) {
        return is(name) || (type == Type.QUOTED_NAME && isWrittenBetween(start + 1, end - 1, name));
    }

    private boolean isWrittenBetween(int from, int to, String text) {
        return to - from == text.length() && sql.regionMatches(true, from, text, 0, text.length());
    }

    /** Reads the symbol only if it comes next, after the spaces and the comments. */
    boolean skip(char symbol) {
        SqlTokens next = nextAfterSpaces();
        return next.is(symbol) && moveTo(next);
    }

    /** Reads the word only if it comes next, after the spaces and the comments. */
    boolean skip(String word) {
        SqlTokens next = nextAfterSpaces();
        return next.is(word) && moveTo(next);
    }

    /**
     * Reads the name of a table or of a column only if it comes next, after the spaces and the comments.
     * @return the name without its schema, its alias and its quotes: Book for "app"."Book", null if another token comes next
     */
    String nextName() {
        boolean withItsSchema = false;
        return nextName(withItsSchema);
    }

    /** As {@link #nextName()}, but app.Book for "app"."Book". */
    String nextNameWithItsSchema() {
        boolean withItsSchema = true;
        return nextName(withItsSchema);
    }

    private String nextName(boolean withItsSchema) {
        SqlTokens next = nextAfterSpaces();
        if (!isPartOfAName(characterAt(next.start))) {
            return null;
        }
        moveTo(next);
        StringBuilder name = new StringBuilder();
        addTo(name, withItsSchema);
        while (isPartOfAName(nextCharacter()) && next()) {
            addTo(name, withItsSchema);
        }
        return name.toString();
    }

    private void addTo(StringBuilder name, boolean withItsSchema) {
        if (is('.') && !withItsSchema) {
            name.setLength(0);
        } else if (type == Type.QUOTED_NAME) {
            name.append(sql, start + 1, end - 1);
        } else if (is('[') && sql.indexOf(']', start) != -1) {
            // A quoted name only here: "[" can also start the index of a PostgreSQL array
            end = sql.indexOf(']', start) + 1;
            name.append(sql, start + 1, end - 1);
        } else {
            name.append(sql, start, end);
        }
    }

    // Reads a copy, so that the current token stays the same
    private SqlTokens nextAfterSpaces() {
        SqlTokens next = new SqlTokens(sql, end);
        boolean spaceOrComment = true;
        while (spaceOrComment) {
            spaceOrComment = next.next() && next.isSpaceOrComment();
        }
        return next;
    }

    private boolean moveTo(SqlTokens other) {
        start = other.start;
        end = other.end;
        type = other.type;
        return true;
    }

    char nextCharacter() {
        return characterAt(end);
    }

    /** @return the first character of the next token, after the spaces and the comments */
    char nextCharacterAfterSpaces() {
        return characterAt(nextAfterSpaces().start);
    }

    /** Appends the current token, or one space for several spaces and comments. */
    void appendTo(StringBuilder text) {
        if (!isSpaceOrComment()) {
            text.append(sql, start, end);
        } else if (text.length() > 0 && text.charAt(text.length() - 1) != ' ') {
            text.append(' ');
        }
    }

}
