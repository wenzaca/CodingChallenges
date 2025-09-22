package com.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class WebCrawlerHandler {
    private Map<String, String> visitedUrlWithContent = new ConcurrentHashMap<>();
    private WebCrawlerClient client = new WebCrawlerClient();
    private ExecutorService executor = Executors.newFixedThreadPool(10);
    private List<Future> tasks = new ArrayList<>();

    public Map<String, String> crawl(String url) throws InterruptedException {
        tasks.add(executor.submit(new Crawler(url, url)));
        executor.awaitTermination(1000, TimeUnit.MINUTES);
        tasks.forEach(task -> {
            try {
                task.get();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                throw new RuntimeException(e);
            }
        });
        return visitedUrlWithContent;
    }


    public class Crawler implements Runnable {
        private String url;
        private String hostname;

        public Crawler(String url, String hostname) {
            this.url = url;
            this.hostname = hostname;
        }

        @Override
        public void run() {
            if (visitedUrlWithContent.containsKey(url) || !url.startsWith(hostname)) {
                return;
            }

            visitedUrlWithContent.put(url, client.fetchData(url));
            Set<String> subDomains = client.fetchSudDomains(url);
            subDomains.forEach(subDomain -> {
                tasks.add(executor.submit(new Crawler(subDomain, this.hostname)));
            });
        }
    }
}
