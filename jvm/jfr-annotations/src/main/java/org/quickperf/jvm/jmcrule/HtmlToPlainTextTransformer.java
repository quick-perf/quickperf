/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmcrule;

import org.jsoup.Jsoup;
import org.jsoup.examples.HtmlToPlainText;
import org.jsoup.nodes.Document;

class HtmlToPlainTextTransformer {

    public static final HtmlToPlainTextTransformer INSTANCE = new HtmlToPlainTextTransformer();

    public String convertHtmlToPlainText(String html) {
        HtmlToPlainText htmlToPlainText = new HtmlToPlainText();
        Document jsoupDocument = Jsoup.parse(html);
        jsoupDocument.select("p").prepend("<br>");
        return htmlToPlainText.getPlainText(jsoupDocument);
    }

}
