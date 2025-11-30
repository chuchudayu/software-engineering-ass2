package assign251_2;

import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

class StressTest {

    /* ① 两百万条 */
    private static final int LOG_COUNT = 2_000_000;

    /* ② 1 KB 固定垃圾 */
    private static final String BODY;

    static {
        StringBuilder sb = new StringBuilder(1024);
        for (int i = 0; i < 1024; i++) sb.append('X');
        BODY = sb.toString();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1000, 10000})
    void stressMemAppenderLinkedList(int maxSize) {
        List<LoggingEvent> list = new ArrayList<>();
        MemAppender appender = MemAppender.getInstance(list);
        appender.setMaxSize(maxSize);
        runStress("MemAppender-LinkedList-max" + maxSize, appender);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 100, 1000, 10000})
    void stressMemAppenderArrayList(int maxSize) {
        List<LoggingEvent> list = new ArrayList<>();
        MemAppender appender = MemAppender.getInstance(list);
        appender.setMaxSize(maxSize);
        runStress("MemAppender-ArrayList-max" + maxSize, appender);
    }

    @Test
    void stressConsoleAppender() {
        ConsoleAppender ca = new ConsoleAppender(new PatternLayout("%m%n"));
        runStress("ConsoleAppender", ca);
    }

    @Test
    void stressFileAppender() throws Exception {
        File temp = File.createTempFile("stress", ".log");
        FileAppender fa = new FileAppender(new PatternLayout("%m%n"), temp.getAbsolutePath(), false);
        runStress("FileAppender", fa);
        temp.deleteOnExit();
    }

    @Test
    void compareLayout() {
        Logger logger = Logger.getLogger("LayoutCompare");
        logger.setLevel(Level.INFO);
        logger.removeAllAppenders();

        // 1. PatternLayout
        PatternLayout pl = new PatternLayout("[%p] %m%n");
        ConsoleAppender ca1 = new ConsoleAppender(pl);
        logger.addAppender(ca1);
        long t1 = stressLog(logger, "PatternLayout");

        // 2. VelocityLayout
        VelocityLayout vl = new VelocityLayout("[$p] $m$n");
        ConsoleAppender ca2 = new ConsoleAppender(vl);
        logger.removeAllAppenders();
        logger.addAppender(ca2);
        long t2 = stressLog(logger, "VelocityLayout");

        System.out.printf("PatternLayout=%d ms, VelocityLayout=%d ms%n", t1, t2);
    }

    /* ===== 公共压力执行 ===== */
    private void runStress(String name, Appender appender) {
        Logger logger = Logger.getLogger("Stress-" + name);
        logger.setLevel(Level.INFO);
        logger.removeAllAppenders();
        logger.addAppender(appender);

        long start = System.currentTimeMillis();
        stressLog(logger, name);
        long end = System.currentTimeMillis();

        System.out.printf("%s: %d ms%n", name, end - start);
    }

    private long stressLog(Logger logger, String tag) {
        long start = System.currentTimeMillis();
        for (int i = 0; i < LOG_COUNT; i++) {
            logger.info(tag + " log line " + i + " " + BODY); // 1 KB 垃圾
        }
        return System.currentTimeMillis() - start;
    }
}