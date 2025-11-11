package com.tcmq.fraudmicroservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class FraudRecord {

    @Id
    public String tradeId;

    public String result; // PASS or FAIL
}

