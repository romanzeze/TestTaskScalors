package org.example;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BookScraper {

    private static final String START_URL =
            "https://books.toscrape.com/catalogue/category/books/fiction_10/index.html";
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; Scraper/1.0)";
    private static final int DELAY_MS = 200;

    private static final Map<String, Integer> RATING_MAP = Map.of(
            "One", 1, "Two", 2, "Three", 3, "Four", 4, "Five", 5);

    private static final Pattern QTY_PATTERN = Pattern.compile("\\((\\d+) available\\)");

    public List<Book> scrape() throws IOException, InterruptedException {
        List<Book> books = new ArrayList<>();
        String currentUrl = START_URL;

        // Collect all books from every listing page
        while (currentUrl != null) {
            Document doc = Jsoup.connect(currentUrl).userAgent(USER_AGENT).timeout(30_000).get();
            for (Element article : doc.select("article.product_pod")) {
                books.add(parseListItem(article));
            }
            Element next = doc.selectFirst("li.next > a");
            currentUrl = (next != null) ? next.absUrl("href") : null;
        }

        // Enrich each book with details from its own page
        for (Book book : books) {
            fetchDetails(book);
            Thread.sleep(DELAY_MS);
        }

        return books;
    }

    private Book parseListItem(Element article) {
        Book book = new Book();

        Element link = article.selectFirst("h3 > a");
        book.setTitle(link.attr("title"));
        book.setDetailUrl(link.absUrl("href"));

        String ratingWord = article.selectFirst("p.star-rating").className()
                .replace("star-rating", "").trim();
        book.setRating(RATING_MAP.getOrDefault(ratingWord, 0));

        String priceText = article.selectFirst("p.price_color").text();
        // Strip currency symbols (handles both £ and the mojibake variant Â£)
        book.setPrice(Double.parseDouble(priceText.replaceAll("[^0-9.]", "")));

        return book;
    }

    private void fetchDetails(Book book) throws IOException {
        Document doc = Jsoup.connect(book.getDetailUrl()).userAgent(USER_AGENT).timeout(30_000).get();

        Element availEl = doc.selectFirst("p.availability");
        if (availEl != null) {
            String text = availEl.text().trim();
            book.setAvailability(text.contains("In stock") ? "In stock" : text);
            Matcher m = QTY_PATTERN.matcher(text);
            book.setAvailableQuantity(m.find() ? Integer.parseInt(m.group(1)) : 0);
        }

        for (Element row : doc.select("table.table tr")) {
            Element th = row.selectFirst("th");
            Element td = row.selectFirst("td");
            if (th != null && "UPC".equals(th.text()) && td != null) {
                book.setUpc(td.text());
                break;
            }
        }
    }
}
