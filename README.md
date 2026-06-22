# Web Scraper — Test Task

Scrapes three sources and writes results to `output/`.

## Build & run

```bash
mvn package -q
java -jar target/TestTask-1.0-SNAPSHOT.jar
```

## Output

| File | Contents |
|------|----------|
| `output/books.json` | ~65 Fiction books from books.toscrape.com |
| `output/quotes-scroll.json` | 100 quotes via JSON API (infinite-scroll page) |
| `output/quotes-js.json` | 100 quotes extracted from inline JS (JS-rendered page) |

## Structure

```
src/main/java/org/example/
├── Main.java                 # entry point — runs all three scrapers in sequence
├── Book.java                 # model
├── Quote.java                # model
├── BookScraper.java          # Part A  — paginates category, then fetches each detail page
├── ScrollQuotesScraper.java  # Part B1 — hits /api/quotes?page=N until has_next=false
└── JsQuotesScraper.java      # Part B2 — extracts var data=[...] from inline <script>
```

## Dependencies

- **jsoup 1.17.2** — HTML fetching & parsing
- **jackson-databind 2.17.0** — JSON serialization
- **maven-shade-plugin** — produces a self-contained fat jar
