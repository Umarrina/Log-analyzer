package academy.formatter;

import academy.entity.statistics.Statistics;

public interface Formatter {
    // цель: привести statistic к нужному формату: json, markdown, adoc
    // будет метод который получает статистику после обработки файл ридером
    // этот метод последовательно будет считывать и делать норм вид
    //

    void format(Statistics statistics, String file);
}
