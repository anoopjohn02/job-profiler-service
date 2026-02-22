package org.job.profile.consumers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.model.JobQAMessage;
import org.job.profile.service.JobQAService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class QAConsumer {

    private final JobQAService service;

    @KafkaListener(topics = "${kafka.topic.ai.qa}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaQAListenerContainerFactory")
    public void consume(@Payload JobQAMessage message) {
        log.info("Received chat message {}", message);
        service.saveQAs(message.getJobId(), message.getUserId(), message.getQa());
        service.saveQASummary(message.getJobId(), message.getUserId(), message.getSummary());

    }
}
