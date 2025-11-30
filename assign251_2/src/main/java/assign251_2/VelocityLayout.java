package assign251_2;

import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;

import java.io.StringWriter;
import java.util.Date; // ← 新增

public class VelocityLayout extends Layout {

    private String pattern;

    public VelocityLayout(String pattern) {
        this.pattern = pattern;
    }

    @SuppressWarnings("unused") // ← 抑制 setPattern 未使用警告
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String format(LoggingEvent event) {
        VelocityContext ctx = new VelocityContext();
        ctx.put("c", event.getLoggerName());
        ctx.put("d", new Date(event.getTimeStamp()));
        ctx.put("m", event.getRenderedMessage());
        ctx.put("p", event.getLevel().toString());
        ctx.put("t", event.getThreadName());
        ctx.put("n", System.lineSeparator());

        StringWriter sw = new StringWriter();
        Velocity.evaluate(ctx, sw, "log", pattern);
        return sw.toString();
    }

    @Override
    public boolean ignoresThrowable() {
        return true;
    }

    public void activateOptions() {
        // Velocity 无需额外配置
    }
}