package org.example.tests;

import org.example.Account;
import org.example.User;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AccountUserIntegrationTest {

    @Test
    public void accountReflectsUserCardNumberAndBalance() {
        // Arrange: connect account and user
        User user = new User();
        user.setCardNumber("1111");

        Account account = new Account();
        account.setUser(user);
        account.setBalance(150.50);

        // Assert: account exposes card number and balance correctly
        assertEquals("2222", account.getAccountNumber());
        assertEquals(150.50, account.getBalance(), 0.0001);
    }
}
