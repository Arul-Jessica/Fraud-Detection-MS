package com.tcmq.fraudmicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class FraudListener {

    private final ObjectMapper mapper = new ObjectMapper();
    private final FraudRepo repo;

    public FraudListener(FraudRepo repo) {
        this.repo = repo;
    }

    @JmsListener(destination = "fraud_requests")
    public void handle(String json) throws Exception {

        TradeMessage msg = mapper.readValue(json, TradeMessage.class);

        System.out.println("🔍 FRAUD CHECK → " + msg.tradeId);

        // simple dummy logic
        String result = msg.quantity > 1000 ? "FAIL" : "PASS";

        FraudRecord rec = new FraudRecord();
        rec.tradeId = msg.tradeId;
        rec.result = result;
        repo.save(rec);

        System.out.println("✅ Fraud Decision: " + result);
    }
}
