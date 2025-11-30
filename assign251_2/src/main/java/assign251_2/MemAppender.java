package assign251_2;

import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemAppender extends AppenderSkeleton {

    private static MemAppender instance;
    private List<LoggingEvent> events;
    private Layout layout;
    private int maxSize = 100;
    private long discardedCount = 0;

    private MemAppender(List<LoggingEvent> events) {
        this.events = events;
    }

    public static synchronized MemAppender getInstance(List<LoggingEvent> events) {
        if (instance == null) {
            instance = new MemAppender(events);
        }
        return instance;
    }

    public void setLayout(Layout layout) {
        this.layout = layout;
    }

    @Override
    protected void append(LoggingEvent event) {
        if (events.size() >= maxSize) {
            events.remove(0);
            discardedCount++;
        }
        events.add(event);
    }

    public List<LoggingEvent> getCurrentLogs() {
        return Collections.unmodifiableList(events);
    }

    public List<String> getEventStrings() {
        List<String> result = new ArrayList<>();
        if (layout == null) return result;
        for (LoggingEvent e : events) {
            result.add(layout.format(e));
        }
        return Collections.unmodifiableList(result);
    }

    public void printLogs() {
        if (layout == null) return;
        for (LoggingEvent e : events) {
            System.out.print(layout.format(e));
        }
        events.clear();
    }

    public long getDiscardedLogCount() {
        return discardedCount;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    // ↓↓↓ 新增：一次性清空日志和计数器
    public void reset() {
        events.clear();
        discardedCount = 0;
    }

    @Override
    public void close() {
        // 可空实现
    }

    @Override
    public boolean requiresLayout() {
        return true;
    }
}