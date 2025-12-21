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
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/MMM/yyy:HH:mm:ss Z", Locale.ENGLISH);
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
        assertThat(logParse.remoteAddress()).isEqualTo(logEntity.remoteAddress());
        assertThat(logParse.remoteUser()).isEqualTo(logEntity.remoteUser());
        assertThat(logParse.zonedDateTime()).isEqualTo(logEntity.zonedDateTime());
        assertThat(logParse.method()).isEqualTo(logEntity.method());
        assertThat(logParse.path()).isEqualTo(logEntity.path());
        assertThat(logParse.protocol()).isEqualTo(logEntity.protocol());
        assertThat(logParse.status()).isEqualTo(logEntity.status());
        assertThat(logParse.bodyBytesSent()).isEqualTo(logEntity.bodyBytesSent());
        assertThat(logParse.httpReferer()).isEqualTo(logEntity.httpReferer());
        assertThat(logParse.httpUserAgent()).isEqualTo(logEntity.httpUserAgent());
    }
}
