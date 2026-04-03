package demo.finance.dashboard.system.service;

import demo.finance.dashboard.system.dto.request.FilterRequest;
import demo.finance.dashboard.system.dto.request.FinancialRecordRequest;
import demo.finance.dashboard.system.dto.response.FinancialRecordResponse;
import demo.finance.dashboard.system.exception.AccessDeniedException;
import demo.finance.dashboard.system.exception.ResourceNotFoundException;
import demo.finance.dashboard.system.models.FinancialRecord;
import demo.finance.dashboard.system.models.User;
import demo.finance.dashboard.system.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FinancialRecordService {

    @Autowired
    private FinancialRecordRepository financialRecordRepository;

    @Autowired
    private UserService userService;

    public FinancialRecordResponse createRecord(FinancialRecordRequest request, Long userId) {
        User user = userService.findById(userId);

        FinancialRecord record = new FinancialRecord();
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());
        record.setUser(user);

        FinancialRecord savedRecord = financialRecordRepository.save(record);
        return mapToResponse(savedRecord);
    }

    public FinancialRecordResponse updateRecord(Long recordId, FinancialRecordRequest request, Long userId, String userRole) {
        FinancialRecord record = financialRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + recordId));

        if (!record.getUser().getId().equals(userId) && !"ADMIN".equals(userRole)) {
            throw new AccessDeniedException("You don't have permission to update this record");
        }

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        FinancialRecord updatedRecord = financialRecordRepository.save(record);
        return mapToResponse(updatedRecord);
    }

    public void deleteRecord(Long recordId, Long userId, String userRole) {
        FinancialRecord record = financialRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + recordId));

        if (!record.getUser().getId().equals(userId) && !"ADMIN".equals(userRole)) {
            throw new AccessDeniedException("You don't have permission to delete this record");
        }

        financialRecordRepository.delete(record);
    }

    public FinancialRecordResponse getRecordById(Long recordId) {
        FinancialRecord record = financialRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + recordId));
        return mapToResponse(record);
    }

    public List<FinancialRecordResponse> getUserRecords(Long userId, FilterRequest filter) {
        User user = userService.findById(userId);
        List<FinancialRecord> records;

        if (filter.getStartDate() != null && filter.getEndDate() != null) {
            records = financialRecordRepository.findByUserAndDateBetween(user, filter.getStartDate(), filter.getEndDate());
        } else if (filter.getType() != null) {
            records = financialRecordRepository.findByUserAndType(user, filter.getType());
        } else if (filter.getCategory() != null) {
            records = financialRecordRepository.findByUserAndCategory(user, filter.getCategory());
        } else {
            records = financialRecordRepository.findByUserOrderByDateDesc(user);
        }

        return records.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<FinancialRecordResponse> getAllRecords() {
        return financialRecordRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private FinancialRecordResponse mapToResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .description(record.getDescription())
                .userId(record.getUser().getId())
                .username(record.getUser().getUsername())
                .build();
    }
}
