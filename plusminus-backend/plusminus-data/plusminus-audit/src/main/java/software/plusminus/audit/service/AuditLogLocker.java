package software.plusminus.audit.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import software.plusminus.audit.model.AuditLogLock;

import javax.persistence.EntityManager;
import javax.persistence.LockModeType;

@Slf4j
@RequiredArgsConstructor
@Component
public class AuditLogLocker {

    private static final Long LOCK_ID = 1L;

    private final EntityManager entityManager;
    private final PlatformTransactionManager transactionManager;

    @Transactional(propagation = Propagation.MANDATORY)
    public void lock() {
        if (entityManager.find(AuditLogLock.class, LOCK_ID) == null) {
            create();
        }
        entityManager.find(AuditLogLock.class, LOCK_ID, LockModeType.PESSIMISTIC_WRITE);
    }

    private void create() {
        TransactionTemplate newTransaction = new TransactionTemplate(transactionManager);
        newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        try {
            newTransaction.executeWithoutResult(status -> entityManager.persist(new AuditLogLock(LOCK_ID)));
        } catch (DataIntegrityViolationException e) {
            log.debug("The audit log lock was created by another transaction", e);
        }
    }

}
