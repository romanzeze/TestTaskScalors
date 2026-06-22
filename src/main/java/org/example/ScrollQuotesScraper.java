package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ScrollQuotesScraper {

    private static final String API_URL = "https://quotes.toscrape.com/api/quotes?page=";
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; Scraper/1.0)";

    public List<Quote> scrape() throws IOException {
        List<Quote> quotes = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        for (int page = 1; ; page++) {
            String json = Jsoup.connect(API_URL + page)
                    .userAgent(USER_AGENT)
                    .ignoreContentType(true)
                    .timeout(30_000)
                    .execute()
                    .body();

            JsonNode root = mapper.readTree(json);
            for (JsonNode q : root.get("quotes")) {
                Quote quote = new Quote();
                quote.setText(q.get("text").asText());
                quote.setAuthor(q.get("author").get("name").asText());
                List<String> tags = new ArrayList<>();
                q.get("tags").forEach(t -> tags.add(t.asText()));
                quote.setTags(tags);
                quotes.add(quote);
            }

            if (!root.get("has_next").asBoolean()) break;
        }

        return quotes;
    }
}
