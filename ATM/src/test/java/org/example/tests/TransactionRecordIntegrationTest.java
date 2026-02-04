package org.example.tests;

import org.example.Account;
import org.example.TransactionRecord;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;

public class TransactionRecordIntegrationTest {

    @Test
    public void transactionRecordLinksAccountAndTimestamp() {
        // Arrange: build a transaction record with account and timestamp
        Account account = new Account();
        TransactionRecord record = new TransactionRecord();
        LocalDateTime now = LocalDateTime.now();

        record.setAccount(account);
        record.setType("DEPOSIT");
        record.setAmount(200.0);
        record.setTimestamp(now);

        // Assert: record retains references and values
        assertEquals(account, record.getAccount());
        assertEquals("DEPOSIT", record.getType());
        assertEquals(200.0, record.getAmount(), 0.0001);
        assertEquals(now, record.getTimestamp());
    }
}
