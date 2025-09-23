package com;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MultiThreadedWebCrawler {
    private final Set<String> visitedUrls = ConcurrentHashMap.newKeySet();
    private final List<Future<?>> tasks = new CopyOnWriteArrayList<>();
    private final ExecutorService executor;
    private final HttpClient httpClient;
    private final Pattern linkPattern = Pattern.compile("href=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
    private final String baseUrl;

    public MultiThreadedWebCrawler(int threadCount, String baseUrl) {
        this.executor = Executors.newFixedThreadPool(threadCount);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.baseUrl = baseUrl;
    }

    public void crawl(String startUrl) {
        tasks.add(executor.submit(() -> crawlPage(startUrl)));
        
        // Wait for all tasks to complete
        tasks.forEach(task -> {
            try {
                task.get();
            } catch (Exception e) {
                System.err.println("Task failed: " + e.getMessage());
            }
        });
        shutdown();
    }

    private void crawlPage(String url) {
        if (!visitedUrls.add(url)) return;
        
        try {
            String content = fetchPage(url);
            System.out.println("Crawled: " + url);
            
            extractLinks(content).forEach(link -> {
                String absoluteUrl = resolveUrl(url, link);
                if (isValidUrl(absoluteUrl) && !visitedUrls.contains(absoluteUrl)) {
                    tasks.add(executor.submit(() -> crawlPage(absoluteUrl)));
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error crawling " + url + ": " + e.getMessage());
        }
    }

    private String fetchPage(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    private Set<String> extractLinks(String html) {
        Set<String> links = ConcurrentHashMap.newKeySet();
        Matcher matcher = linkPattern.matcher(html);
        
        while (matcher.find()) {
            links.add(matcher.group(1));
        }
        
        return links;
    }

    private String resolveUrl(String baseUrl, String link) {
        try {
            URI base = URI.create(baseUrl);
            return base.resolve(link).toString();
        } catch (Exception e) {
            return link;
        }
    }

    private boolean isValidUrl(String url) {
        return url.startsWith("http") && url.contains(baseUrl);
    }

    public void shutdown() {
        executor.shutdown();
    }

    public static void main(String[] args) {
        MultiThreadedWebCrawler crawler = new MultiThreadedWebCrawler(5, "example.com");
        crawler.crawl("https://example.com");
    }
}
