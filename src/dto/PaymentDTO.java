package dto;

import java.math.BigDecimal;

public class PaymentDTO {
    private String orderInfo;
    private BigDecimal amount;
    private int bookingId;
    private String paymentMethod;

    // Các hàm Getter và Setter
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}



