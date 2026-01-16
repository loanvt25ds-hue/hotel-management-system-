package dto;

import java.math.BigDecimal;

public class RevenueDTO {
    private String date;
    private BigDecimal total;

    public RevenueDTO(String date, BigDecimal total) {
        this.date = date;
        this.total = total;
    }

    public String getDate() { return date; }
    public BigDecimal getTotal() { return total; }
}
