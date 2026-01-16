package model;

import java.math.BigDecimal;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class rooms {

    private int roomId;
    private String roomType;
    private BigDecimal pricePerNight;

    // Các trường bind với TableView
    private final StringProperty roomNumber;
    private final StringProperty guestName;
    private final StringProperty status;
    private final StringProperty stayInfo;

    // Constructor mặc định
    public rooms() {
        this.roomNumber = new SimpleStringProperty("");
        this.guestName = new SimpleStringProperty("");
        this.status = new SimpleStringProperty("Available");
        this.stayInfo = new SimpleStringProperty(""); // bắt buộc khởi tạo final
    }

    // Constructor đầy đủ
    public rooms(int roomId, String roomNumber, String roomType, BigDecimal pricePerNight, String status, String guestName, String stayInfo) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;

        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.status = new SimpleStringProperty(status);
        this.guestName = new SimpleStringProperty(guestName);
        this.stayInfo = new SimpleStringProperty(stayInfo);
    }

    // Getters / Setters bình thường
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }

    // Property getters để TableView bind
    public String getRoomNumber() { return roomNumber.get(); }
    public void setRoomNumber(String roomNumber) { this.roomNumber.set(roomNumber); }
    public StringProperty roomNumberProperty() { return roomNumber; }

    public String getGuestName() { return guestName.get(); }
    public void setGuestName(String guestName) { this.guestName.set(guestName); }
    public StringProperty guestNameProperty() { return guestName; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }

    public String getStayInfo() { return stayInfo.get(); }
    public void setStayInfo(String stayInfo) { this.stayInfo.set(stayInfo); }
    public StringProperty stayInfoProperty() { return stayInfo; }
}
