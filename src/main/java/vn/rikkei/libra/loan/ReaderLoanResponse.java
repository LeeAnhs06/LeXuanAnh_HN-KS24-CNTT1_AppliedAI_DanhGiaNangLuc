package vn.rikkei.libra.loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ReaderLoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        LocalDate borrowedAt,
        LocalDate dueDate,
        LocalDate returnedAt,
        Integer renewCount,
        String status,
        long overdueDays,
        long lateFee) {

    /** Tính trạng thái, số ngày quá hạn và phí trễ hạn theo ngày hiện tại. */
    public static ReaderLoanResponse from(Loan loan, LocalDate today) {
        String status;
        long overdueDays;
        if (loan.getReturnedAt() != null) {
            status = "RETURNED";
            overdueDays = loan.getReturnedAt().isAfter(loan.getDueDate())
                    ? ChronoUnit.DAYS.between(loan.getDueDate(), loan.getReturnedAt())
                    : 0;
        } else if (loan.getDueDate().isBefore(today)) {
            status = "OVERDUE";
            overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), today);
        } else {
            status = "ACTIVE";
            overdueDays = 0;
        }
        return new ReaderLoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getBorrowedAt(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                loan.getRenewCount(),
                status,
                overdueDays,
                overdueDays * 5000L);
    }
}
