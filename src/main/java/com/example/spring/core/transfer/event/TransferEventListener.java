package com.example.spring.core.listener;

import com.example.spring.core.audit.AuditService;
import com.example.spring.core.transfer.event.TransferCompletedEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
@Component
public class TransferEventListener {
    private final AuditService audit;

    public TransferEventListener(AuditService audit) {
        this.audit = audit;
    }


    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransferCompleted(TransferCompletedEvent event) {
        String threadName = Thread.currentThread().getName();
        System.out.printf("[%s] Начинаем обработку события для перевода #%d...%n", threadName, event.transferId());
        try {
            // Имитация медленной отправки в текущем (асинхронном) потоке
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Поток был прерван");
        }
        System.out.printf(
                "Успешный перевод #%d на сумму %s со счета %d на счет %d%n",
                event.transferId(),
                event.amount(),
                event.fromAccountId(),
                event.toAccountId()
        );
        audit.log("Transfer completed: " + event.transferId());


    }

}
