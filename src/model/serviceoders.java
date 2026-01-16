package model;

import java.math.BigDecimal;
import java.util.Date;

    public class serviceoders  {
        private int orderId;
        private int bookingId;
        private String serviceName;
        private BigDecimal unitPrice;
        private int quantity;
        private BigDecimal totalPrice;
        private Date createdAt;

        public serviceoders() {}

        public serviceoders(int orderId, int bookingId, String serviceName, BigDecimal unitPrice,
                            int quantity, BigDecimal totalPrice, Date createdAt) {
            this.orderId = orderId;
            this.bookingId = bookingId;
            this.serviceName = serviceName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.totalPrice = totalPrice;
            this.createdAt = createdAt;
        }

        // Getters and Setters
        public int getOrderId() { return orderId; }
        public void setOrderId(int orderId) { this.orderId = orderId; }

        public int getBookingId() { return bookingId; }
        public void setBookingId(int bookingId) { this.bookingId = bookingId; }

        public String getServiceName() { return serviceName; }
        public void setServiceName(String serviceName) { this.serviceName = serviceName; }

        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

        public Date getCreatedAt() { return createdAt; }
        public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    }


