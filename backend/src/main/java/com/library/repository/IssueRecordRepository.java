package com.library.repository;
import com.library.entity.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {
    List<IssueRecord> findAllByOrderByIssueDateDesc();
    List<IssueRecord> findByUserIdOrderByIssueDateDesc(Long userId);
    List<IssueRecord> findByUserIdAndReturnDateIsNull(Long userId);
    List<IssueRecord> findByReturnDateIsNull();
    boolean existsByBookIdAndReturnDateIsNull(Long bookId);
}
