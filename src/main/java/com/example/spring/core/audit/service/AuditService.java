package com.example.spring.core.audit.service;


import com.example.spring.core.audit.entity.AuditLog;
import com.example.spring.core.audit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuditService {
    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) {
        this.repo = repo;
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void  log(String msg) {
        repo.save(new AuditLog(msg));
    }
}
