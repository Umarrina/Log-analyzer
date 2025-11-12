package academy.parser;

import academy.entity.LogEntity;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {
    // method for convert string to log
    public LogEntity parseStringToLogEntity(String log) {
        String pattern = "^(\\S+) - (\\S+) \\[([^\\]]+)\\] \"([^\"]+)\" (\\d+) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
        Matcher m = Pattern.compile(pattern).matcher(log);
        if (m.matches()) {
            String remoteAddress = m.group(1);
            String remoteUser = m.group(2);
            ZonedDateTime zonedDateTime = ZonedDateTime.parse(m.group(3), formatter);
            String request = m.group(4);
            int status = Integer.parseInt(m.group(5));
            int bodyBytesSent = Integer.parseInt(m.group(6));
            String httpReferer = m.group(7);
            String httpUserAgent = m.group(8);

            return new LogEntity(
                    remoteAddress,
                    remoteUser,
                    zonedDateTime,
                    request,
                    status,
                    bodyBytesSent,
                    httpReferer,
                    httpUserAgent);
        }
        return null;
    }
}
