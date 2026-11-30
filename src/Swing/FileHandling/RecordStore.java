package Swing.FileHandling;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** [PATTERN: Repository - supporting] Loads, validates and saves a list of CsvRecord objects through FileManager. */
public class RecordStore<T extends CsvRecord> {
    private final FileManager file;
    private final List<T> records = new ArrayList<>();
    private int skipped;

    /** Loads the file, then backs it up if any line was unreadable. */
    public RecordStore(String fileName, int fieldCount, Function<String[], T> parser) {
        file = new FileManager(fileName);
        file.readLines().forEach(line -> load(line, fieldCount, parser));
        if (skipped > 0) {
            file.backup();
        }
    }

    /** Parses one line, counting it as skipped when it is wrong. */
    private void load(String line, int fieldCount, Function<String[], T> parser) {
        if (line.isBlank()) {
            return;
        }
        String[] fields = line.split(",", -1);
        try {
            if (fields.length != fieldCount) {
                throw new IllegalArgumentException("expected " + fieldCount + " fields");
            }
            records.add(parser.apply(fields));
        } catch (RuntimeException e) {
            skipped++;
        }
    }

    /** Returns the live list of records. */
    public List<T> all() {
        return records;
    }

    /** Returns how many lines were skipped. */
    public int skipped() {
        return skipped;
    }

    /** Writes all records back to the file. */
    public void save() {
        file.writeLines(records.stream().map(CsvRecord::toCsv).toList());
    }
}
