package academy.parser;

import static org.assertj.core.api.Assertions.assertThat;

import academy.entity.LogEntity;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.junit.jupiter.api.Test;

public class LogParserTest {

    @Test
    public void parseStringToLogEntityTest() {
        LogParser logParser = new LogParser();
        String log =
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MMM/yyy:HH:mm:ss Z", Locale.ENGLISH);
        ZonedDateTime zonedDateTime = ZonedDateTime.parse("17/May/2015:08:05:32 +0000", formatter);
        LogEntity logEntity = new LogEntity(
                "93.180.71.3",
                "-",
                zonedDateTime,
                "GET",
                "/downloads/product_1",
                "HTTP/1.1",
                304,
                0,
                "-",
                "Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)");
        LogEntity logParse = logParser.parseStringToLogEntity(log);
        assertThat(logParse.getRemoteAddress()).isEqualTo(logEntity.getRemoteAddress());
        assertThat(logParse.getRemoteUser()).isEqualTo(logEntity.getRemoteUser());
        assertThat(logParse.getZonedDateTime()).isEqualTo(logEntity.getZonedDateTime());
        assertThat(logParse.getMethod()).isEqualTo(logEntity.getMethod());
        assertThat(logParse.getPath()).isEqualTo(logEntity.getPath());
        assertThat(logParse.getProtocol()).isEqualTo(logEntity.getProtocol());
        assertThat(logParse.getStatus()).isEqualTo(logEntity.getStatus());
        assertThat(logParse.getBodyBytesSent()).isEqualTo(logEntity.getBodyBytesSent());
        assertThat(logParse.getHttpReferer()).isEqualTo(logEntity.getHttpReferer());
        assertThat(logParse.getHttpUserAgent()).isEqualTo(logEntity.getHttpUserAgent());
    }
}
