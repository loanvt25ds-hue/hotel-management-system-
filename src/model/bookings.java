package model;


import java.math.BigDecimal;
import java.util.Date;

    public class bookings {
        private int bookingId;
        private int guestId;
        private int roomId;
        private int userId;
        private BigDecimal roomPrice;
        private BigDecimal totalAmount;
        private String paymentStatus; // 'Unpaid', 'Paid'
        private String status;// 'Booked', 'CheckedIn', 'CheckedOut', 'Cancelled'
        private String guestName; // Để nhận full_name từ SQL
        private String notes;     // Để nhận ghi chú
        private Date checkIn;
        private Date checkOut;
        public bookings() {}

        public bookings (int bookingId, int guestId, int roomId, int userId, Date checkIn, Date checkOut,
                       BigDecimal roomPrice, BigDecimal totalAmount, String paymentStatus, String status) {
            this.bookingId = bookingId;
            this.guestId = guestId;
            this.roomId = roomId;
            this.userId = userId;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.roomPrice = roomPrice;
            this.totalAmount = totalAmount;
            this.paymentStatus = paymentStatus;
            this.status = status;
        }

        // Getters and Setters

        public int getBookingId() { return bookingId; }
        public void setBookingId(int bookingId) { this.bookingId = bookingId; }

        public int getGuestId() { return guestId; }
        public void setGuestId(int guestId) { this.guestId = guestId; }

        public int getRoomId() { return roomId; }
        public void setRoomId(int roomId) { this.roomId = roomId; }

        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }

        public Date getCheckIn() { return checkIn; }
        public void setCheckIn(Date checkIn) { this.checkIn = checkIn; }

        public Date getCheckOut() { return checkOut; }
        public void setCheckOut(Date checkOut) { this.checkOut = checkOut; }

        public BigDecimal getRoomPrice() { return roomPrice; }
        public void setRoomPrice(BigDecimal roomPrice) { this.roomPrice = roomPrice; }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getGuestName() { return guestName; }
        public void setGuestName(String guestName) { this.guestName = guestName; }

        public void setCheckOutDate(Date checkOutDate) { this.checkOut = checkOutDate; }

    }


