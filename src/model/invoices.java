package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class invoices {
    private int invoiceId;
    private int bookingId;
    private BigDecimal totalAmount;
    private String paymentStatus;
    private String guestName;
    private String roomNumber;
    private Timestamp paymentDate;
    private Timestamp createdAt; // hoặc checkInDate

    public Timestamp getCreatedAt() {
        return createdAt;
    }
    public invoices() {}

    // Constructor này giúp sửa lỗi ở ảnh {57D39B...}
    public invoices(int bookingId, BigDecimal totalAmount, String paymentStatus) {
        this.bookingId = bookingId;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    // Getter/Setter chuẩn - BẮT BUỘC phải có để DAO và Controller hết lỗi đỏ
    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }
}