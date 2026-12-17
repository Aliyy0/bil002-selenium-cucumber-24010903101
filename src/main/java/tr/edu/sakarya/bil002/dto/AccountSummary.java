package tr.edu.sakarya.bil002.dto;

public record AccountSummary(String accountNumber, double totalDeposited, double totalWithdrawn,
                             int transactionCount) {
}
