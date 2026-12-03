package de.qaware.ekg.awb.importer.owidcovidonline.bl;

import de.qaware.ekg.awb.sdk.awbapi.repository.FilterDimension;
import de.qaware.ekg.awb.sdk.datamodel.RawSeriesData;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URISyntaxException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class OwidCovidOnlineMetricParserTest {
    private static final String CORRECT_FILE = "testdata/validateFile_correct.csv";
    private static final String CATALOG_FILE = "testdata/catalogFormat.csv";

    @Test
    void parseToRawSeriesStream() throws URISyntaxException {
        File input = new File(ClassLoader.getSystemResource(CORRECT_FILE).toURI());

        Stream<RawSeriesData> actual = OwidCovidOnlineMetricParser.parseToRawSeriesStream(input);

        List<RawSeriesData> collect = actual.collect(Collectors.toUnmodifiableList());
        assertThat(collect).hasSize(37);
    }

    @Test
    void parseCatalogFormat() throws URISyntaxException {
        // OWID data catalog (compact.csv): 'country' instead of 'location', continent after the metrics
        File input = new File(ClassLoader.getSystemResource(CATALOG_FILE).toURI());

        List<RawSeriesData> series = OwidCovidOnlineMetricParser.parseToRawSeriesStream(input)
                .collect(Collectors.toUnmodifiableList());

        // 2 countries x 5 metrics (total_cases, new_cases, new_deaths, positive_rate, population)
        assertThat(series).hasSize(10);
        RawSeriesData germanyDeaths = series.stream()
                .filter(s -> "Germany".equals(s.getLabel(FilterDimension.HOST.name())) && "new_deaths".equals(s.getMetricName()))
                .findFirst().orElseThrow();
        assertThat(germanyDeaths.getLabel(FilterDimension.HOST_GROUP.name())).isEqualTo("Europe");
        assertThat(germanyDeaths.getLabel(FilterDimension.METRIC_GROUP.name())).isEqualTo("DEATHS");
        assertThat(germanyDeaths.getValues()).hasSize(2);
        assertThat(series).noneMatch(s -> "code".equals(s.getMetricName()) || "continent".equals(s.getMetricName()));
        RawSeriesData world = series.stream().filter(s -> "World".equals(s.getLabel(FilterDimension.HOST.name()))).findFirst().orElseThrow();
        assertThat(world.getLabel(FilterDimension.HOST_GROUP.name())).isEqualTo("Non-Continent");
    }
}
