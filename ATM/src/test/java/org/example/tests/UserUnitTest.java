package org.example.tests;

import org.example.User;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class UserUnitTest {

    @Test
    public void settersAndGetters_workAsExpected() {
        // Arrange: populate all user fields
        User user = new User();
        user.setId(7);
        user.setFullName("Test User");
        user.setCardNumber("9999");
        user.setUsername("test_user");
        user.setPin("1234");
        user.setRole("CUSTOMER");

        // Assert: getters return the values set by setters
        assertEquals(7, user.getId());
        assertEquals("Test User", user.getFullName());
        assertEquals("9999", user.getCardNumber());
        assertEquals("test_user", user.getUsername());
        assertEquals("1234", user.getPin());
        assertEquals("CUSTOMER", user.getRole());
    }
}
