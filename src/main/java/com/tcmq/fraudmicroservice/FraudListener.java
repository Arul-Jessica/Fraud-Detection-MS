package com.tcmq.fraudmicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class FraudListener {

    private final ObjectMapper mapper = new ObjectMapper();
    private final FraudRepo repo;
    private final JmsTemplate jms;

    public FraudListener(FraudRepo repo, JmsTemplate jms) {
        this.repo = repo;
        this.jms = jms;
    }

    @JmsListener(destination = "fraud_requests")
    public void handle(String json) throws Exception {
        TradeMessage msg = mapper.readValue(json, TradeMessage.class);
        System.out.println("FRAUD CHECK : " + msg.tradeId);

        String result = msg.quantity > 9000 ? "FAIL" : "PASS";

        FraudRecord rec = new FraudRecord();
        rec.tradeId = msg.tradeId;
        rec.result = result;
        repo.save(rec);

        System.out.println("Fraud Decision: " + result);

        TradeMessage resultMsg = new TradeMessage();
        resultMsg.tradeId = msg.tradeId;
        resultMsg.source = "FRAUD";
        resultMsg.decision = result;
        resultMsg.quantity = msg.quantity;
        resultMsg.timestamp = java.time.Instant.now().toString();

        String resultJson = mapper.writeValueAsString(resultMsg);
        jms.convertAndSend("fraud_results", resultJson);

        System.out.println("Published to fraud_results → " + resultJson);
    }
}
