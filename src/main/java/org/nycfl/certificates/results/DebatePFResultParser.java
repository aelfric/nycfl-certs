package org.nycfl.certificates.results;

import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.nycfl.certificates.EliminationRound;
import org.nycfl.certificates.School;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DebatePFResultParser implements ResultParser {
    private final boolean variableTeamSize;

    public DebatePFResultParser() {
        this(false);
    }

    private DebatePFResultParser(boolean variableTeamSize) {
        this.variableTeamSize = variableTeamSize;
    }

    public static DebatePFResultParser variableTeam() {
        return new DebatePFResultParser(true);
    }

    @Override
    public List<Result> parseResultsCSV(Map<String, School> schoolsMap,
                                        EliminationRound eliminationRound,
                                        InputStream inputStream) {
        CSVParser parse = getParser(inputStream);
        List<Result> results = new ArrayList<>();
        List<String> headerNames = parse.getHeaderNames();
        for (CSVRecord csvRecord : getRecords(parse)) {
            Result result = new Result();
            result.code = csvRecord.get("Code");
            result.eliminationRound = eliminationRound;
            result.school = schoolsMap.computeIfAbsent(
                    result.code.substring(0, result.code.length() - 3),
                    School::fromCode);
            try {
                result.numWins = Integer.valueOf(getOrAlternateColumn(
                    csvRecord,
                    "WinPm",
                    "WinPr",
                    "Win"));
            } catch (IllegalArgumentException _){
                result.numWins = 0;
            }
            if (variableTeamSize) {
                List<String> names = teamNames(csvRecord);
                result.name = String.join(" & ", names);
                result.count = names.size();
            } else {
                result.name = headerNames.contains("Name 2")
                    ? csvRecord.get("Name 1") + " & " + csvRecord.get("Name 2")
                    : getOrAlternateColumn(csvRecord, "Name 1", "Name");
                result.count = 2;
            }
            result.place = Integer.parseInt(getOrAlternateColumn(
                csvRecord,
                "Place",
                "Ranking").replace("T-",""));
            results.add(result);
        }
        return results;
    }

    private List<String> teamNames(CSVRecord record) {
        List<String> names = new ArrayList<>();
        for (int i = 1; record.isSet("Name " + i); i++) {
            String name = record.get("Name " + i).strip();
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return names.isEmpty() ? List.of(record.get("Name")) : names;
    }
}
