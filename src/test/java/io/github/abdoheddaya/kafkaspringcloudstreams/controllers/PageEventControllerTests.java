package io.github.abdoheddaya.kafkaspringcloudstreams.controllers;

import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.kstream.internals.TimeWindow;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PageEventControllerTests {
    @Test
    @SuppressWarnings("unchecked")
    void analyticsWaitsForStoreAndClosesIterator() {
        InteractiveQueryService queries = mock(InteractiveQueryService.class);
        ReadOnlyWindowStore<String, Long> store = mock(ReadOnlyWindowStore.class);
        KeyValueIterator<Windowed<String>, Long> iterator = mock(KeyValueIterator.class);
        when(queries.<ReadOnlyWindowStore<String, Long>>getQueryableStore(eq("count-store"), any()))
                .thenThrow(new InvalidStateStoreException("STARTING"))
                .thenReturn(store);
        when(store.fetchAll(any(Instant.class), any(Instant.class))).thenReturn(iterator);
        when(iterator.hasNext()).thenReturn(true, false);
        when(iterator.next()).thenReturn(
                new KeyValue<>(new Windowed<>("P1", new TimeWindow(0, 5000)), 2L));
        PageEventController controller = new PageEventController();
        ReflectionTestUtils.setField(controller, "interactiveQueryService", queries);

        Map<String, Long> first = controller.analytics().blockFirst(Duration.ofSeconds(10));

        assertThat(first).containsEntry("P1", 2L);
        verify(iterator).close();
    }
}
