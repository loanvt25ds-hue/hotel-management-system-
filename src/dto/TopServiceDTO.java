
package dto;

import java.math.BigDecimal;

    public class TopServiceDTO {
        private String serviceName;
        private BigDecimal revenue;

        public TopServiceDTO(String serviceName, BigDecimal revenue) {
            this.serviceName = serviceName;
            this.revenue = revenue;
        }

        public String getServiceName() { return serviceName; }
        public BigDecimal getRevenue() { return revenue; }
    }


