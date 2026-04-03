package demo.finance.dashboard.system.dto.response;

import demo.finance.dashboard.system.models.enums.RecordType;
import lombok.Data;
import lombok.Builder;
import java.time.LocalDate;

@Data
@Builder
public class FinancialRecordResponse {
    private Long id;
    private Double amount;
    private RecordType type;
    private String category;
    private LocalDate date;
    private String description;
    private Long userId;
    private String username;
}
