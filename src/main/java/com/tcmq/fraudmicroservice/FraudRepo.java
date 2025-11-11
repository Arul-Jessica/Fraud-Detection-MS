package com.tcmq.fraudmicroservice;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudRepo extends JpaRepository<FraudRecord, String> {}
