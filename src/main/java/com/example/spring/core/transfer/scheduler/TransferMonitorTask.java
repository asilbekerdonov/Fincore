package com.example.spring.core.transfer.scheduler;

import com.example.spring.core.transfer.entity.Status;

import com.example.spring.core.transfer.repository.TransferRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
// Импортируйте ваш репозиторий, например:
// import com.example.spring.core.repository.TransferRepository;


@Component
@ConditionalOnProperty(
        prefix = "fincore.monitor",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class TransferMonitorTask {

     private final TransferRepository transferRepository;

    public TransferMonitorTask(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @Scheduled(fixedDelayString = "${fincore.monitor.delay-ms:60000}")
    public void monitorTransfers() {
        System.out.println("Запуск проверки зависших или проблемных переводов...");

        // Вызов метода репозитория, который делает SELECT COUNT(...) на стороне БД
         long count = transferRepository.countByStatus(Status.PENDING);

        System.out.println("Найдено переводов в обработке: " + count);
    }
}
