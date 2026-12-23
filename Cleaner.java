// Dataset cleaner
// Reads messy.csv, removes repeated rows, fills in missing values,
// and points out numbers that look wrong.
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class Cleaner {
    static final int ROWS_TO_SHOW = 5;  // make this bigger to see more clean rows

    static boolean isMissing(String text) {
        return text.equals("") || text.equals("?") || text.equalsIgnoreCase("NA")
                || text.equalsIgnoreCase("N/A") || text.equalsIgnoreCase("null");
    }

    static boolean isNumber(String text) {
        try {
            Double.parseDouble(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Shows 3 instead of 3.0
    static String tidy(double number) {
        if (number == Math.round(number)) {
            return "" + Math.round(number);
        }
        return "" + number;
    }

    static String mostCommon(ArrayList<String> values) {
        HashMap<String, Integer> counts = new HashMap<>();
        String best = values.get(0);
        for (String value : values) {
            if (counts.containsKey(value)) {
                counts.put(value, counts.get(value) + 1);
            } else {
                counts.put(value, 1);
            }
            if (counts.get(value) > counts.get(best)) {
                best = value;
            }
        }
        return best;
    }

    static String joinRow(String[] row) {
        String line = row[0];
        for (int i = 1; i < row.length; i++) {
            line += "," + row[i];
        }
        return line;
    }

    public static void main(String[] args) throws FileNotFoundException {
        ArrayList<String[]> rows = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();
        int total = 0;
        int duplicates = 0;
        int broken = 0;

        // Step 1: read the file, skipping rows we have already seen
        Scanner file = new Scanner(new File("messy.csv"));
        String[] columns = file.nextLine().trim().split(",");
        while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (line.equals("")) {
                continue;  // skip empty lines
            }
            total++;
            // The -1 keeps empty values at the end of a line
            String[] row = line.split(",", -1);
            if (row.length != columns.length) {
                broken++;
                continue;
            }
            for (int c = 0; c < row.length; c++) {
                row[c] = row[c].trim();
                if (isMissing(row[c])) {
                    row[c] = "";
                }
            }
            // add() gives false if this row is already in the set
            if (seen.add(joinRow(row))) {
                rows.add(row);
            } else {
                duplicates++;
            }
        }
        file.close();

        System.out.println("Rows at the start: " + total);
        System.out.println("Duplicates removed: " + duplicates);
        System.out.println("Broken rows removed: " + broken);
        System.out.println();

        // Step 2: check each column
        for (int c = 0; c < columns.length; c++) {
            ArrayList<String> values = new ArrayList<>();
            boolean allNumbers = true;
            for (String[] row : rows) {
                if (!row[c].equals("")) {
                    values.add(row[c]);
                    if (!isNumber(row[c])) {
                        allNumbers = false;
                    }
                }
            }
            int missing = rows.size() - values.size();
            if (values.size() == 0) {
                System.out.println(columns[c] + ": completely empty");
                continue;
            }

            String fill;
            if (allNumbers) {
                ArrayList<Double> numbers = new ArrayList<>();
                for (String value : values) {
                    numbers.add(Double.parseDouble(value));
                }
                Collections.sort(numbers);

                // Fill gaps with the middle value (the median).
                // One huge number can ruin an average, but not a median.
                fill = tidy(numbers.get(numbers.size() / 2));

                // Point out numbers far away from the middle half.
                // Don't delete them, because they might be real.
                double low = numbers.get(numbers.size() / 4);
                double high = numbers.get(numbers.size() * 3 / 4);
                double spread = high - low;
                for (double number : numbers) {
                    if (number < low - 3 * spread || number > high + 3 * spread) {
                        System.out.println(columns[c] + ": " + tidy(number) + " looks wrong");
                    }
                }
            } else {
                fill = mostCommon(values);
            }

            if (missing > 0) {
                for (String[] row : rows) {
                    if (row[c].equals("")) {
                        row[c] = fill;
                    }
                }
                System.out.println(columns[c] + ": filled " + missing + " missing with " + fill);
            }
        }

        // Step 3: show the clean data
        System.out.println("\nClean rows: " + rows.size() + ". The first few:");
        System.out.println(joinRow(columns));
        for (int i = 0; i < rows.size() && i < ROWS_TO_SHOW; i++) {
            System.out.println(joinRow(rows.get(i)));
        }
    }
}
