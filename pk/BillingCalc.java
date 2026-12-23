import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BillingCalc {

    static final double CONTENT_PER_M2 = 42.0;
    static final double PER_PERSON     = 180.0;

    static final String RESULT_PREFIX = "Начисление по лицевому счёту";

    static final String HISTORY_FILE = "history.txt";
    static final String JOURNAL_FILE = "journal.txt";

    public static class Result {
        public boolean accepted;
        public String phrase;
        public String historyLine;
    }

    static String currentTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public static Result calculate(String employee, String account,
                                   String areaStr, String peopleStr) {
        Result r = new Result();

        if (account == null || account.trim().isEmpty()
                || areaStr == null || areaStr.trim().isEmpty()
                || peopleStr == null || peopleStr.trim().isEmpty()) {
            r.accepted = false;
            r.phrase = "Ввод не принят";
            return r;
        }

        double area;
        int people;
        try {
            area = Double.parseDouble(areaStr.trim());
            people = Integer.parseInt(peopleStr.trim());
        } catch (NumberFormatException e) {
            r.accepted = false;
            r.phrase = "Ввод не принят";
            return r;
        }

        if (area <= 0 || people <= 0) {
            r.accepted = false;
            r.phrase = "Ввод не принят";
            return r;
        }

        double total = area * CONTENT_PER_M2 + people * PER_PERSON;
        String totalStr;
        if (total == Math.floor(total)) {
            totalStr = String.valueOf((long) total);
        } else {
            totalStr = String.valueOf(total);
        }

        String phrase = RESULT_PREFIX + ": " + totalStr;
        String time = currentTime();
        if (employee == null) employee = "";

        r.accepted = true;
        r.phrase = phrase;
        r.historyLine = time + ", " + employee + ", "
                + account + ", " + areaStr + ", " + peopleStr
                + " — " + phrase;

        appendJournal("[INFO] " + time + ", " + employee + ", " + phrase);

        return r;
    }

    public static void logReject(String employee) {
        if (employee == null) employee = "";
        appendJournal("[ERROR] " + currentTime() + ", " + employee
                + ", Ввод не принят");
    }

    public static void logClear(String employee) {
        if (employee == null) employee = "";
        appendJournal("[INFO] " + currentTime() + ", " + employee
                + ", История очищена");
    }

    static void appendJournal(String line) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(JOURNAL_FILE, true),
                        StandardCharsets.UTF_8))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
        }
    }

    public static String loadHistory() {
        File f = new File(HISTORY_FILE);
        if (!f.exists()) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (!first) sb.append("\n");
                sb.append(line);
                first = false;
            }
        } catch (IOException e) {
            return "";
        }
        return sb.toString();
    }

    public static String loadJournal() {
        File f = new File(JOURNAL_FILE);
        if (!f.exists()) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (!first) sb.append("\n");
                sb.append(line);
                first = false;
            }
        } catch (IOException e) {
            return "";
        }
        return sb.toString();
    }

    public static void saveHistory(String content) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(HISTORY_FILE),
                        StandardCharsets.UTF_8))) {
            bw.write(content);
        } catch (IOException e) {
        }
    }

    public static void clearHistoryFile() {
        saveHistory("");
    }
}