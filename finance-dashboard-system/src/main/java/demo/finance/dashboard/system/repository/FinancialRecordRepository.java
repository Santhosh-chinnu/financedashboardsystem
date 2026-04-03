package demo.finance.dashboard.system.repository;

import demo.finance.dashboard.system.models.FinancialRecord;
import demo.finance.dashboard.system.models.User;
import demo.finance.dashboard.system.models.enums.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {
    List<FinancialRecord> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
    List<FinancialRecord> findByUserAndType(User user, RecordType type);
    List<FinancialRecord> findByUserAndCategory(User user, String category);
    List<FinancialRecord> findByUserOrderByDateDesc(User user);

    @Query("SELECT SUM(f.amount) FROM FinancialRecord f WHERE f.user = :user AND f.type = :type AND f.date BETWEEN :startDate AND :endDate")
    Double sumByUserAndTypeAndDateBetween(@Param("user") User user, @Param("type") RecordType type,
                                          @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT f.category, SUM(f.amount) FROM FinancialRecord f WHERE f.user = :user AND f.type = :type GROUP BY f.category")
    List<Object[]> getCategoryWiseTotals(@Param("user") User user, @Param("type") RecordType type);
}

