package assign251_2;

import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class MemAppenderTest {

    private MemAppender appender;
    private Logger logger;

    @BeforeEach
    void setUp() {
        // 1. 每次用全新的 logger 名字，彻底隔离
        String uniqueName = "TestLogger-" + System.nanoTime();
        logger = Logger.getLogger(uniqueName);
        logger.setLevel(Level.ALL);

        // 2. 全新空列表 + 单例重置
        List<LoggingEvent> freshList = new ArrayList<>();
        appender = MemAppender.getInstance(freshList);
        appender.reset();          // 清空单例内部数据
        appender.setMaxSize(3);

        logger.addAppender(appender);
    }

    @Test
    void singletonSameInstance() {
        List<LoggingEvent> dummy = new ArrayList<>();
        MemAppender a2 = MemAppender.getInstance(dummy);
        assertSame(appender, a2);
    }

    @Test
    void logsAreStored() {
        logger.info("hello");
        assertEquals(1, appender.getCurrentLogs().size());
    }

    @Test
    void oldestRemovedWhenFull() {
        logger.info("1");
        logger.info("2");
        logger.info("3");
        logger.info("4");          // 第 4 条会把第 1 条挤掉
        assertEquals(3, appender.getCurrentLogs().size());
        assertEquals(1, appender.getDiscardedLogCount());
    }
}