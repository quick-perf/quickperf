/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Finds the names of the tables read by a SELECT statement, subqueries included: the names after <code>FROM</code>,
 * after <code>JOIN</code>, and after the commas of a <code>FROM</code> clause. This is not an SQL parser: the name of a
 * function in a <code>FROM</code> clause is also given for example.
 */
class SelectedTables {

    private static final Set<String> JOINS = setOf("JOIN", "STRAIGHT_JOIN", "APPLY");

    private static final Set<String> BEFORE_A_TABLE = setOf("ONLY", "LATERAL");

    private static final Set<String> STARTS_OF_A_SUBQUERY = setOf("WITH", "VALUES");

    private static final Set<String> ENDS_OF_THE_FROM_CLAUSE = setOf("WHERE", "GROUP", "HAVING", "ORDER");

    /**
     * The whole statement, or what is between two parentheses.
     */
    private static class Block {

        private boolean select;

        private boolean fromClause;

        private boolean tableExpected;

        private void enterFromClause() {
            fromClause = true;
            tableExpected = true;
        }

        private void leaveFromClause() {
            fromClause = false;
            tableExpected = false;
        }

    }

    private final String sql;

    private final Deque<Block> blocks = new ArrayDeque<>();

    private final Set<String> tables = new LinkedHashSet<>();

    private int position;

    private String previousWord = "";

    private SelectedTables(String sql) {
        this.sql = sql;
        blocks.push(new Block());
    }

    /**
     * @return the names without quotes, and with the schema if the statement gives it: <code>my_schema.my_table</code>.
     * Nothing if the end of a literal is not sure, because the names would not be sure either.
     */
    static Collection<String> of(String select) {
        SelectedTables selectedTables = new SelectedTables(select);
        selectedTables.find();
        return selectedTables.tables;
    }

    private void find() {
        while (position < sql.length()) {
            char character = sql.charAt(position);
            if (sql.startsWith("--", position)) {
                skipAfter("\n", position + 2);
            } else if (sql.startsWith("/*", position)) {
                skipAfter("*/", position + 2);
            } else if (character == '\'') {
                int start = position + 1;
                skipAfter("'", start);
                if (!isALiteral(sql.substring(start, position))) {
                    tables.clear();
                    return;
                }
                previousWord = "";
            } else if (isNameCharacter(character)) {
                String name = readName();
                readWord(name, name.toUpperCase(Locale.ROOT));
            } else if (isOpeningQuote(character)) {
                readWord(readName(), "");
            } else {
                if (!Character.isWhitespace(character)) {
                    readSymbol(character);
                    previousWord = "";
                }
                position++;
            }
        }
    }

    // With MySQL, \' does not end a literal: 'it\'s'. With the other databases, a literal can end with a backslash, as in
    // LIKE ? ESCAPE '\'
    private static boolean isALiteral(String textAndEndQuote) {
        return textAndEndQuote.equals("\\'")
            || textAndEndQuote.equals("\\\\'")
            || textAndEndQuote.endsWith("'") && !textAndEndQuote.endsWith("\\'");
    }

    private void skipAfter(String end, int from) {
        int endPosition = sql.indexOf(end, from);
        position = endPosition == -1 ? sql.length() : endPosition + end.length();
    }

    // Reads my_table, my_schema.my_table, "my_schema"."my_table"...
    private String readName() {
        StringBuilder name = new StringBuilder();
        while (position < sql.length()) {
            char character = sql.charAt(position);
            boolean startOfPart = name.length() == 0 || name.charAt(name.length() - 1) == '.';
            if (isNameCharacter(character) || character == '.') {
                name.append(character);
                position++;
            } else if (startOfPart && isOpeningQuote(character)) {
                int start = position + 1;
                skipAfter(character == '[' ? "]" : String.valueOf(character), start);
                name.append(sql, start, Math.max(start, position - 1));
            } else {
                break;
            }
        }
        return name.toString();
    }

    private static boolean isNameCharacter(char character) {
        return Character.isLetterOrDigit(character) || "_$#@".indexOf(character) != -1;
    }

    private boolean isOpeningQuote(char character) {
        if (character == '[') {
            // Not the brackets of an array: ids[1]
            return position == 0 || !isNameCharacter(sql.charAt(position - 1));
        }
        return character == '"' || character == '`';
    }

    // The keyword is empty if the word is between quotes
    private void readWord(String word, String keyword) {

        Block block = blocks.peek();

        if (keyword.equals("SELECT")) {
            block.select = true;
            block.leaveFromClause();
        } else if (block.tableExpected && STARTS_OF_A_SUBQUERY.contains(keyword)) {
            block.leaveFromClause();
        } else if (block.tableExpected && !BEFORE_A_TABLE.contains(keyword)) {
            tables.add(word);
            block.tableExpected = false;
        } else if (block.select && keyword.equals("FROM") && !previousWord.equals("DISTINCT")) {
            // Not the FROM of extract(year from birth_date), nor the one of IS DISTINCT FROM
            block.enterFromClause();
        } else if (!previousWord.equals("FOR")) {
            // Not an index hint of MySQL, in the FROM clause: USE INDEX FOR ORDER BY (my_index)
            if (block.fromClause && JOINS.contains(keyword)) {
                block.tableExpected = true;
            } else if (ENDS_OF_THE_FROM_CLAUSE.contains(keyword)) {
                block.leaveFromClause();
            }
        }

        previousWord = keyword;

    }

    private void readSymbol(char symbol) {
        Block block = blocks.peek();
        if (symbol == '(') {
            Block newBlock = new Block();
            if (block.tableExpected) {
                // A subquery or tables: FROM (team JOIN player ON ...)
                newBlock.enterFromClause();
                block.tableExpected = false;
            }
            blocks.push(newBlock);
        } else if (symbol == ')' && blocks.size() > 1) {
            blocks.pop();
        } else if (symbol == ',' && block.fromClause) {
            block.tableExpected = true;
        }
    }

    private static Set<String> setOf(String... words) {
        return new HashSet<>(Arrays.asList(words));
    }

}
