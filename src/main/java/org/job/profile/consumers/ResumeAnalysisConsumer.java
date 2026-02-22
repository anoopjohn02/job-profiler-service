package org.job.profile.consumers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.job.profile.model.JobResumeAnalysisMessage;
import org.job.profile.service.JobResumeAnalysisService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
@Slf4j
@Component
@RequiredArgsConstructor
public class ResumeAnalysisConsumer {

    private final JobResumeAnalysisService service;

    @KafkaListener(
            topics = "${kafka.topic.ai.resume-analysis}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaAnalysisListenerContainerFactory"
    )
    public void consume(@Payload JobResumeAnalysisMessage message) {
        log.info("Received resume analysis message {}", message);
        service.saveReport(message.getJobId(), message.getUserId(), message.getAnalysis());
    }

    @KafkaListener(topics = "ai-resume-analysis-test",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaAnalysisListenerContainerFactory")
    public void testConsume(JobResumeAnalysisMessage message) {
        log.info("Received resume analysis test message {}", message.getAnalysis().getReport());
        throw new RuntimeException("Test exception");
    }
}
