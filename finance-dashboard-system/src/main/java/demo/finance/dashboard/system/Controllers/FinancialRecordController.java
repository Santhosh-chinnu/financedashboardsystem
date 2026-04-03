package demo.finance.dashboard.system.Controllers;


import demo.finance.dashboard.system.dto.request.FilterRequest;
import demo.finance.dashboard.system.dto.request.FinancialRecordRequest;
import demo.finance.dashboard.system.dto.response.FinancialRecordResponse;
import demo.finance.dashboard.system.security.CustomUserDetails;
import demo.finance.dashboard.system.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {

    @Autowired
    private FinancialRecordService financialRecordService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<FinancialRecordResponse> createRecord(
            @Valid @RequestBody FinancialRecordRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        FinancialRecordResponse response = financialRecordService.createRecord(request, currentUser.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<FinancialRecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecordRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        FinancialRecordResponse response = financialRecordService.updateRecord(id, request, currentUser.getId(), currentUser.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<Void> deleteRecord(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        financialRecordService.deleteRecord(id, currentUser.getId(), currentUser.getRole());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public ResponseEntity<FinancialRecordResponse> getRecordById(@PathVariable Long id) {
        FinancialRecordResponse response = financialRecordService.getRecordById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN') and (#userId == authentication.principal.id or hasRole('ADMIN'))")
    public ResponseEntity<List<FinancialRecordResponse>> getUserRecords(
            @PathVariable Long userId,
            @ModelAttribute FilterRequest filter) {
        List<FinancialRecordResponse> records = financialRecordService.getUserRecords(userId, filter);
        return ResponseEntity.ok(records);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FinancialRecordResponse>> getAllRecords() {
        List<FinancialRecordResponse> records = financialRecordService.getAllRecords();
        return ResponseEntity.ok(records);
    }
}