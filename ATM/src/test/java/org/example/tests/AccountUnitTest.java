package org.example.tests;

import org.example.Account;
import org.example.User;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AccountUnitTest {

    @Test
    public void getAccountNumber_returnsCardNumberWhenUserPresent() {
        // Arrange: build a user and attach it to an account
        User user = new User();
        user.setCardNumber("1234");
        Account account = new Account();
        account.setUser(user);

        // Assert: account number reflects the user's card number
        assertEquals("1234", account.getAccountNumber());
    }

    @Test
    public void getAccountNumber_returnsNAWhenUserMissing() {
        // Arrange: account with no user attached
        Account account = new Account();

        // Assert: account number falls back to N/A
        assertEquals("N/A", account.getAccountNumber());
    }
}
