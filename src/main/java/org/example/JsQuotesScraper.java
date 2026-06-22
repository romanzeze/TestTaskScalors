package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JsQuotesScraper {

    private static final String BASE_URL = "https://quotes.toscrape.com";
    private static final String START_URL  = "https://quotes.toscrape.com/js/";
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; Scraper/1.0)";
    private static final String DATA_MARKER = "var data = ";

    public List<Quote> scrape() throws IOException {
        List<Quote> quotes = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        String currentUrl = START_URL;

        while (currentUrl != null) {
            Document doc = Jsoup.connect(currentUrl).userAgent(USER_AGENT).timeout(30_000).get();

            for (Element script : doc.select("script")) {
                String content = script.html();
                int start = content.indexOf(DATA_MARKER);
                if (start < 0) continue;

                // Walk from '[' to its matching ']' counting bracket depth
                String rest = content.substring(start + DATA_MARKER.length()).trim();
                String jsonArray = extractJsonArray(rest);
                if (jsonArray == null) continue;

                JsonNode arr = mapper.readTree(jsonArray);
                for (JsonNode q : arr) {
                    Quote quote = new Quote();
                    quote.setText(q.get("text").asText());
                    quote.setAuthor(q.get("author").asText());
                    List<String> tags = new ArrayList<>();
                    q.get("tags").forEach(t -> tags.add(t.asText()));
                    quote.setTags(tags);
                    quotes.add(quote);
                }
                break;
            }

            Element next = doc.selectFirst("li.next > a");
            currentUrl = (next != null) ? BASE_URL + next.attr("href") : null;
        }

        return quotes;
    }

    /**
     * Finds the JSON array that starts at position 0 of {@code src} by counting
     * bracket depth, correctly skipping over string literals and escape sequences.
     */
    private String extractJsonArray(String src) {
        if (src.isEmpty() || src.charAt(0) != '[') return null;

        int depth = 0;
        boolean inString = false;
        char stringChar = 0;

        for (int i = 0; i < src.length(); i++) {
            char c = src.charAt(i);
            if (inString) {
                if (c == '\\') { i++; continue; }          // skip escaped char
                if (c == stringChar) inString = false;
            } else if (c == '"' || c == '\'') {
                inString = true;
                stringChar = c;
            } else if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth == 0) return src.substring(0, i + 1);
            }
        }
        return null;
    }
}
