package nexttrip.app.domain.payload.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateFinanceRequest {

    private BigDecimal stayPay;
    private BigDecimal movePay;
    private BigDecimal eatPay;
    private BigDecimal actPay;
    private BigDecimal otherPay;
}
