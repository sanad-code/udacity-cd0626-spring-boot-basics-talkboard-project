package com.devsummit.talkboard.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {
    List<AuditEntry> findByTargetTypeAndTargetId(String targetType, Long targetId);
}
