package io.github.abdoheddaya.kafkaspringcloudstreams.controllers;

import io.github.abdoheddaya.kafkaspringcloudstreams.events.PageEvent;

import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.apache.kafka.streams.errors.InvalidStateStoreException;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
public class PageEventController {
    @Autowired
    private StreamBridge streamBridge;

    @Autowired
    private InteractiveQueryService interactiveQueryService;


    @GetMapping("/publish")
    public PageEvent publish(String name, String topic){
        PageEvent event = new PageEvent(
                name,
                Math.random()>0.5?"U1":"U2",
                new Date(), 10+new Random().nextInt(1000));
        streamBridge.send(topic, event);
        return event;
    }


    @GetMapping(path = "/analytics",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, Long>> analytics(){
        return Flux.interval(Duration.ofSeconds(1))
                .concatMap(sequence -> Mono.fromCallable(this::readCounts)
                        // Startup and rebalancing temporarily make stores unavailable.
                        // Keep the SSE connection alive and retry on the next tick.
                        .onErrorResume(InvalidStateStoreException.class, error -> Mono.empty()));
    }

    Map<String, Long> readCounts() {
        Map<String, Long> counts = new HashMap<>();
        ReadOnlyWindowStore<String, Long> windowStore =
                interactiveQueryService.getQueryableStore("count-store", QueryableStoreTypes.windowStore());
        Instant now = Instant.now();
        try (KeyValueIterator<Windowed<String>, Long> iterator =
                     windowStore.fetchAll(now.minusMillis(5000), now)) {
            while (iterator.hasNext()) {
                KeyValue<Windowed<String>, Long> next = iterator.next();
                counts.put(next.key.key(), next.value);
            }
        }
        return counts;
    }


}
