package org.nycfl.certificates.results;

import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.nycfl.certificates.CSVUtils;
import org.nycfl.certificates.EliminationRound;
import org.nycfl.certificates.EventType;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatExceptionOfType;

class ResultParserTest {
    final ResultParser rp = (_, _, _) -> null;

    @ParameterizedTest
    @CsvSource({
        "DEBATE_BQ,Name,Ada,1,Ada",
        "DEBATE_BQ,'Name 1,Name 2','Ada,',1,Ada",
        "DEBATE_BQ,'Name 1,Name 2','Ada,Bea',2,Ada & Bea",
        "DEBATE_WSD,'Name 1,Name 2,Name 3,Name 4,Name 5','Ada,Bea,Cam,,',3,Ada & Bea & Cam",
        "DEBATE_WSD,'Name 1,Name 2,Name 3,Name 4,Name 5','Ada,Bea,Cam,Dan,Eli',5,Ada & Bea & Cam & Dan & Eli",
        "DEBATE_PF,Name,Ada & Bea,2,Ada & Bea",
        "DEBATE_CX,'Name 1,Name 2','Ada,Bea',2,Ada & Bea"
    })
    void parsesDebateEntries(String type, String columns, String names, int count, String expected) {
        EventType event = EventType.valueOf(type);
        String csv = "Code,Ranking,WinPr," + columns + "\nAcademy AB,T-1,4," + names;
        Result result = event.parseResults(new HashMap<>(), EliminationRound.FINALIST,
            new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8))).getFirst();

        assertThat(result.getName()).isEqualTo(expected);
        assertThat(result.getCount()).isEqualTo(count);
        assertThat(result.getPlace()).isEqualTo(1);
        assertThat(result.getNumWins()).isEqualTo(4);
        assertThat(event.schoolMapper().apply(result.getSchool())).isEqualTo("Academy");
        assertThat(event.hasSpeakerAwards()).isTrue();
    }

    @Test
    void canHandleAlternateColumnNames() throws Exception {
        try (final CSVParser parse = CSVParser.parse(
            """
                col1,col2
                "abc","def"
                """, CSVUtils.CSV_FORMAT
        )) {
            final CSVRecord strings = parse.getRecords().getFirst();

            assertThat(rp.getOrAlternateColumn(strings, "col3", "col2")).isEqualTo("def");
        }
    }

    @Test
    void canGetNamedColumn() throws Exception {
        try (final CSVParser parse = CSVParser.parse(
            """
                col1,col2
                "abc","def"
                """, CSVUtils.CSV_FORMAT
        )) {
            final CSVRecord strings = parse.getRecords().getFirst();

            assertThat(rp.getOrAlternateColumn(strings, "col1")).isEqualTo("abc");
        }
    }

    @Test
    void failsIfColumnDoesNotExist() throws Exception {
        try (final CSVParser parse = CSVParser.parse(
            """
                col1,col2
                "abc","def"
                """, CSVUtils.CSV_FORMAT
        )) {
            final CSVRecord strings = parse.getRecords().getFirst();

            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> rp.getOrAlternateColumn(strings, "col4", "col5"));
        }
    }

    @Test
    void canProvideFallbackValues() throws Exception {
        try (final CSVParser parse = CSVParser.parse(
            """
                col1,col2
                "abc","def"
                """, CSVUtils.CSV_FORMAT
        )) {
            final CSVRecord strings = parse.getRecords().getFirst();

            assertThat(rp.getOrDefault(strings, "col3", "Default")).isEqualTo("Default");
        }
    }

}
