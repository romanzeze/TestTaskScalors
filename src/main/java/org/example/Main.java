package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        new File("output").mkdirs();

        System.out.println("Scraping fiction books...");
        List<Book> books = new BookScraper().scrape();
        System.out.println("Found " + books.size() + " books.");
        System.out.println("Writing output/books.json...");
        mapper.writeValue(new File("output/books.json"), books);

        System.out.println("Scraping scroll quotes...");
        List<Quote> scrollQuotes = new ScrollQuotesScraper().scrape();
        System.out.println("Found " + scrollQuotes.size() + " quotes.");
        System.out.println("Writing output/quotes-scroll.json...");
        mapper.writeValue(new File("output/quotes-scroll.json"), scrollQuotes);

        System.out.println("Scraping JavaScript quotes...");
        List<Quote> jsQuotes = new JsQuotesScraper().scrape();
        System.out.println("Found " + jsQuotes.size() + " quotes.");
        System.out.println("Writing output/quotes-js.json...");
        mapper.writeValue(new File("output/quotes-js.json"), jsQuotes);
    }
}
