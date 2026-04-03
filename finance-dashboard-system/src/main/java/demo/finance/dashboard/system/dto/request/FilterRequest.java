package demo.finance.dashboard.system.dto.request;

import demo.finance.dashboard.system.models.enums.RecordType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FilterRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private RecordType type;
    private String category;
}
