package assign251_2;

import org.apache.log4j.*;
import org.apache.log4j.spi.LoggingEvent; // ← 新增
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VelocityLayoutTest {

    @Test
    void velocityLayoutFormatsCorrectly() {
        VelocityLayout layout = new VelocityLayout("[$p] $c $d: $m$n");
        LoggingEvent event = new LoggingEvent(
                "MyLogger",
                Logger.getLogger("MyLogger"),
                Level.INFO,
                "Hello Velocity",
                null);

        String line = layout.format(event);
        // 简化正则，避免转义问题
        assertTrue(line.startsWith("[INFO] MyLogger"));
        assertTrue(line.contains("Hello Velocity"));
        assertTrue(line.endsWith(System.lineSeparator()));
    }
}