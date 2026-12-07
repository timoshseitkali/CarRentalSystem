
package carrental;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoryService {
    private final List<String> history = new ArrayList<>();

    public void addRecord(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "History description cannot be empty."
            );
        }

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        );

        history.add(timestamp + " - " + description);
    }

    public void displayHistory() {
        if (history.isEmpty()) {
            System.out.println("No operations recorded yet.");
            return;
        }

        System.out.println("\n===== OPERATION HISTORY =====");

        for (String record : history) {
            System.out.println(record);
        }
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }
}
