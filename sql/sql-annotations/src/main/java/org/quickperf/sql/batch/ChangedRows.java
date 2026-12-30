/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The rows that an UPDATE or a DELETE changes: the conditions of its WHERE clause, with their values.
 * <p>
 * An order that is paid, then shipped, is the same row twice: there is nothing to group. A loop changes another row each
 * time.
 */
class ChangedRows {

    private static class Condition {

        private final StringBuilder sql = new StringBuilder();

        private final List<Integer> parameterNumbers = new ArrayList<>();

    }

    private ChangedRows() {}

    /** @param queries one for each row with Statement.addBatch(sql), otherwise only one */
    static String of(List<QueryInfo> queries) {
        List<String> changedRows = new ArrayList<>();
        for (QueryInfo query : queries) {
            changedRows.add(of(query));
        }
        // A batch can change the same rows again in another order
        Collections.sort(changedRows);
        return changedRows.toString();
    }

    static String of(QueryInfo query) {

        // For example: update Orders set status=?, version=? where id=? and version=?
        StringBuilder changes = new StringBuilder();
        List<Condition> conditions = new ArrayList<>();
        readChangesAndConditions(query.getQuery(), changes, conditions);

        // "id=3 and version=0", then "id=3 and version=1", is the same row. "or" separates two conditions as "and" does:
        // "id=3 and (version=1 or version is null)" is this row too
        List<Condition> conditionsOnOtherColumns = withoutConditionsOn(changedColumnsIn(changes.toString()), conditions);

        // Without another condition, the changed columns identify the rows: update Book set author_id=null where author_id=?
        return withValues(conditionsOnOtherColumns.isEmpty() ? conditions : conditionsOnOtherColumns, query);

    }

    private static void readChangesAndConditions(String sql, StringBuilder changes, List<Condition> conditions) {
        StringBuilder current = changes;
        Condition condition = null;
        int depth = 0;
        int subselectDepth = 0;
        int parameterNumber = 0;
        SqlTokens tokens = new SqlTokens(sql);
        while (tokens.next()) {
            boolean inASubselect = subselectDepth > 0;
            if (       (condition == null && tokens.is("where") && depth == 0)
                    || (condition != null && (tokens.is("and") || tokens.is("or")) && !inASubselect)) {
                condition = new Condition();
                conditions.add(condition);
                current = condition.sql;
                continue;
            }
            tokens.appendTo(current);
            if (tokens.is('(')) {
                depth++;
            } else if (tokens.is(')')) {
                depth--;
                if (depth < subselectDepth) {
                    subselectDepth = 0;
                }
            } else if (tokens.is("select") && !inASubselect) {
                subselectDepth = depth;
            } else if (tokens.is('?')) {
                parameterNumber++;
                if (condition != null) {
                    condition.parameterNumbers.add(parameterNumber);
                }
            }
        }
    }

    private static Set<String> changedColumnsIn(String changes) {
        Set<String> changedColumns = new HashSet<>();
        SqlTokens tokens = new SqlTokens(changes);
        int depth = 0;
        while (tokens.next()) {
            if (tokens.is('(')) {
                depth++;
            } else if (tokens.is(')')) {
                depth--;
            } else if (depth == 0 && (tokens.is("set") || tokens.is(','))) {
                // Not between parentheses: a subselect can contain "column = value" too
                String column = tokens.nextName();
                if (column != null && tokens.nextCharacterAfterSpaces() == '=') {
                    changedColumns.add(column.toLowerCase(Locale.ENGLISH));
                }
            }
        }
        return changedColumns;
    }

    private static List<Condition> withoutConditionsOn(Set<String> columns, List<Condition> conditions) {
        List<Condition> otherConditions = new ArrayList<>();
        for (Condition condition : conditions) {
            if (!columns.contains(comparedColumnOf(condition))) {
                otherConditions.add(condition);
            }
        }
        return otherConditions;
    }

    /** @return null if the condition does not compare a column, for example "exists (select ...)" */
    private static String comparedColumnOf(Condition condition) {
        SqlTokens tokens = new SqlTokens(condition.sql.toString());
        boolean parenthesis = true;
        while (parenthesis) {
            parenthesis = tokens.skip('(');
        }
        String column = tokens.nextName();
        boolean compared = "=<>!".indexOf(tokens.nextCharacterAfterSpaces()) != -1
                        || tokens.skip("in")
                        || (tokens.skip("not") && tokens.skip("in"));
        return column != null && compared ? column.toLowerCase(Locale.ENGLISH) : null;
    }

    // Converts only the values of the given conditions: an UPDATE can also set a large document
    private static String withValues(List<Condition> conditions, QueryInfo query) {
        StringBuilder changedRows = new StringBuilder();
        for (Condition condition : conditions) {
            changedRows.append(condition.sql.toString().trim()).append(' ');
        }
        // One list of parameters for each row of a batch
        List<String> rows = new ArrayList<>();
        for (List<ParameterSetOperation> parameters : query.getParametersList()) {
            Map<Object, Object> valueByIndex = valueByIndexOf(parameters);
            StringBuilder row = new StringBuilder();
            for (Condition condition : conditions) {
                for (Integer parameterNumber : condition.parameterNumbers) {
                    // deepToString, because an id can be an array of bytes
                    row.append(Arrays.deepToString(new Object[] {valueByIndex.get(parameterNumber)}));
                }
            }
            rows.add(row.toString());
        }
        Collections.sort(rows);
        return changedRows.append(rows).toString();
    }

    // datasource-proxy gives the values in the order of the setXxx calls: only their index is sure
    private static Map<Object, Object> valueByIndexOf(List<ParameterSetOperation> parameters) {
        Map<Object, Object> valueByIndex = new HashMap<>();
        for (ParameterSetOperation parameter : parameters) {
            // The arguments after the value are not compared: the Calendar of setTimestamp holds the current time
            Object[] indexAndValue = parameter.getArgs();
            valueByIndex.put(indexAndValue[0], indexAndValue[1]);
        }
        return valueByIndex;
    }

}
