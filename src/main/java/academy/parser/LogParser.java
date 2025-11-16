package academy.parser;

import academy.entity.LogEntity;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {
    // method for convert string to log

    // TODO Программа должна быть способна обрабатывать логи NGINX-сервера в приведенном ниже формате. В случае, если по
    // какой-то причине строка не соответсвует данному формату, данная непредвиденная ситуация должна быть залогирована
    // с уровнем логирования WARN, а сама строка - пропущена.
    public LogEntity parseStringToLogEntity(String log) {
        String pattern =
                "^(\\S+) - (\\S+) \\[([^\\]]+)\\] \"([^\"\s]+) ([^\"\s]+) ([^\"]+)\" (\\d+) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
        Matcher m = Pattern.compile(pattern).matcher(log);
        if (m.matches()) {
            String remoteAddress = m.group(1);
            String remoteUser = m.group(2);
            ZonedDateTime zonedDateTime = ZonedDateTime.parse(m.group(3), formatter);
            String method = m.group(4);
            String path = m.group(5);
            String protocol = m.group(6);
            int status = Integer.parseInt(m.group(7));
            int bodyBytesSent = Integer.parseInt(m.group(8));
            String httpReferer = m.group(9);
            String httpUserAgent = m.group(10);

            return new LogEntity(
                    remoteAddress,
                    remoteUser,
                    zonedDateTime,
                    method,
                    path,
                    protocol,
                    status,
                    bodyBytesSent,
                    httpReferer,
                    httpUserAgent);
        } else {
            throw new IllegalArgumentException("Invalid log entry");
        }
    }
}
