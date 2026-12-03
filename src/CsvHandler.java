import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.math.BigDecimal;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class CsvHandler {


    private static Path resolvePath(String filePath) {
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            return path;
        }
        // If running from project root (IntelliJ default) and path starts with "../", strip "../"
        if (filePath.startsWith("../")) {
            Path rootPath = Paths.get(filePath.substring(3));
            if (Files.exists(rootPath)) {
                return rootPath;
            }
        }
        return path;
    }
    // load the data of a specific column in csv file into Array
    public static String[] readColumn(String filePath, String columnName) throws IOException {
        Path path = resolvePath(filePath);
        int targetIndex = -1;
        int rowCount = 0;

        // Pass 1: Find the target column index and count how many data rows exist
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return new String[0];
            }

            String[] headers = headerLine.split(",");
            for (int i = 0; i < headers.length; i++) {
                if (headers[i].trim().equals(columnName)) {
                    targetIndex = i;
                    break;
                }
            }

            if (targetIndex == -1) {
                throw new IllegalArgumentException("Column not found: " + columnName);
            }

            while (reader.readLine() != null) {
                rowCount++;
            }
        }

        // Pass 2: Allocate the exact String[] size and fill the column values
        String[] columnValues = new String[rowCount];
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            reader.readLine(); // Skip the header line
            int index = 0;
            String line;

            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",", -1);
                if (targetIndex < cols.length) {
                    columnValues[index] = cols[targetIndex];
                } else {
                    columnValues[index] = "";
                }
                index++;
            }
        }

        return columnValues;
    }


    /**
     * Gets a specific cell value as a String for the matching userID.
     * Returns null if the userID is not found.
     */
    public static String getEntry(String filePath, String columnName, String userID) throws IOException {
        Path path = resolvePath(filePath);

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return null;
            }

            String[] headers = headerLine.split(",");
            int idIndex = -1;
            int targetIndex = -1;

            for (int i = 0; i < headers.length; i++) {
                String header = headers[i].trim();
                if (header.equals("userID")) {
                    idIndex = i;
                }
                if (header.equals(columnName)) {
                    targetIndex = i;
                }
            }

            if (idIndex == -1) {
                throw new IllegalArgumentException("Column 'userID' not found in: " + filePath);
            }
            if (targetIndex == -1) {
                throw new IllegalArgumentException("Column not found: " + columnName);
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",", -1);
                if (idIndex < cols.length && cols[idIndex].equals(userID)) {
                    if (targetIndex < cols.length) {
                        return cols[targetIndex];
                    } else {
                        return "";
                    }
                }
            }
        }

        return null; // User ID not found
    }

    /**
     * Gets a numeric cell value (such as userBalance) as a double for the matching userID.
     */
    public static double getDoubleEntry(String filePath, String columnName, String userID) throws IOException {
        String value = getEntry(filePath, columnName, userID);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("No value found for userID '" + userID + "' in column '" + columnName + "'");
        }
        return Double.parseDouble(value.trim());
    }

    // Update the Balance of user when they deposit or withdraw money successfully (query by userID)
    public static void saveBalanceToCSV(
            String filepath,
            String columnName,
            String userID,
            double newBalance) throws IOException {

        Path path = resolvePath(filepath);
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + filepath);
        }

        // Pass 1: Count total lines in the file to allocate a fixed String[]
        int totalLines = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            while (reader.readLine() != null) {
                totalLines++;
            }
        }

        if (totalLines <= 1) {
            throw new IllegalArgumentException("CSV file has no data rows to update.");
        }

        // Pass 2: Read all lines into a String[]
        String[] lines = new String[totalLines];
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            for (int i = 0; i < totalLines; i++) {
                lines[i] = reader.readLine();
            }
        }

        // Find column indexes from the header row
        String[] headers = lines[0].split(",");
        int idIndex = -1;
        int targetIndex = -1;

        for (int i = 0; i < headers.length; i++) {
            String header = headers[i].trim();
            if (header.equals("userID")) {
                idIndex = i;
            }
            if (header.equals(columnName)) {
                targetIndex = i;
            }
        }

        if (idIndex == -1) {
            throw new IllegalArgumentException("Column 'userID' not found in: " + filepath);
        }
        if (targetIndex == -1) {
            throw new IllegalArgumentException("Column not found: " + columnName);
        }

        // Format balance without scientific notation (e.g., 20260000 instead of 2.026E7)
        String formattedBalance = BigDecimal.valueOf(newBalance)
                .stripTrailingZeros()
                .toPlainString();

        // Find the matching userID row and update its balance column
        boolean userFound = false;
        for (int i = 1; i < lines.length; i++) {
            String[] cols = lines[i].split(",", -1);
            if (idIndex < cols.length && cols[idIndex].equals(userID)) {
                if (targetIndex < cols.length) {
                    cols[targetIndex] = formattedBalance;
                    lines[i] = String.join(",", cols);
                    userFound = true;
                    break;
                }
            }
        }

        if (!userFound) {
            throw new IllegalArgumentException("User ID not found: " + userID);
        }

        // Pass 3: Write the updated lines back to the CSV file
        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (int i = 0; i < lines.length; i++) {
                writer.write(lines[i]);
                writer.newLine();
            }
        }
    }

    // Generate Next transaction ID (Look through the csv file `transaction.csv`, then count the number of rows. The next transaction ID is number of rows + 1)
    public static String generateNextTransactionID(String filepath) throws IOException {
        Path path = resolvePath(filepath);

        int dataRows = 0;

        if (Files.exists(path)) {
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine(); // Skip header
                if (header != null) {
                    while (reader.readLine() != null) {
                        dataRows++;
                    }
                }
            }
        }

        int nextNumber = dataRows + 1;
        return String.format("TX%06d", nextNumber); // e.g., TX000001, TX000002, ...
    }

    
    // Save (APPEND) the transaction into CSV file, `transaction.csv`
    public static void saveTransactionToCSV(
            String filepath,
            String transactionID,
            String userID,
            String type,
            double previousBalance,
            double amount,
            double newBalance,
            String currencySymbol) throws IOException {

        Path path = resolvePath(filepath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        boolean writeHeader = !Files.exists(path) || Files.size(path) == 0;

        String date = LocalDate.now().toString();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        String prevBalStr = formatNumber(previousBalance);
        String amountStr = formatNumber(amount);
        String newBalStr = formatNumber(newBalance);

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            if (writeHeader) {
                writer.write("transactionID,userID,type,previousBalance,amount,newBalance,currency,date,time");
                writer.newLine();
            }

            String row = String.join(",",
                    transactionID,
                    userID,
                    type,
                    prevBalStr,
                    amountStr,
                    newBalStr,
                    currencySymbol,
                    date,
                    time
            );

            writer.write(row);
            writer.newLine();
        }
    }

    private static String formatNumber(double value) {
        return BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString();
    }


    // get the a specfic user's transaction, querying by its userID and store them in 2D array
    public static String[][] getTransactionsByUserID(String filepath, String userID) throws IOException {
        Path path = resolvePath(filepath);
        if (!Files.exists(path)) {
            return new String[0][0];
        }

        // Pass 1: Count how many rows belong to this userID
        int matchCount = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return new String[0][0];
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",", -1);
                if (cols.length > 1 && cols[1].equals(userID)) {
                    matchCount++;
                }
            }
        }

        if (matchCount == 0) {
            return new String[0][0];
        }

        // Pass 2: Allocate exact String[][] and populate matching transaction rows
        String[][] userTransactions = new String[matchCount][];
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            reader.readLine(); // Skip header
            int idx = 0;
            String line;

            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(",", -1);
                if (cols.length > 1 && cols[1].equals(userID)) {
                    userTransactions[idx] = cols;
                    idx++;
                }
            }
        }

        return userTransactions;
    }


}
