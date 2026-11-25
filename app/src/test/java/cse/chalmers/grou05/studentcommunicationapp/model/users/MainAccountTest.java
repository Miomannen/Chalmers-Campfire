package cse.chalmers.grou05.studentcommunicationapp.model.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MainAccountTest {

    @Test
    void emailIsEmptyByDefault() {
        MainAccount account = new MainAccount("1", "Alice");

        assertEquals("", account.getEmail());
    }

    @Test
    void setEmailChangesEmail() {
        MainAccount account = new MainAccount("1", "Alice", "alice@student.chalmers.se");

        account.setEmail("alice@example.com");

        assertEquals("alice@example.com", account.getEmail());
    }

    @Test
    void invalidEmailThrowsAndKeepsOldEmail() {
        MainAccount account = new MainAccount("1", "Alice", "alice@example.com");

        assertThrows(IllegalArgumentException.class, () -> account.setEmail("not an email"));
        assertThrows(IllegalArgumentException.class, () -> account.setEmail("alice@nodot"));
        assertEquals("alice@example.com", account.getEmail());
    }
}
