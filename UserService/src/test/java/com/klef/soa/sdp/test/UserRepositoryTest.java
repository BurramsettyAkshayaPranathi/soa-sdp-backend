
package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.soa.sdp.entity.Role;
import com.klef.soa.sdp.entity.User;
import com.klef.soa.sdp.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest
{
    @Autowired
    private UserRepository repository;

    @Test
    void testFindAllUsers()
    {
        List<User> users = repository.findAll();
        assertNotNull(users);
        assertFalse(users.isEmpty());
        System.out.println("Total Users: " + users.size());
    }

    @Test
    void testFindUserById()
    {
        Optional<User> user = repository.findById(6L);
        assertTrue(user.isPresent());
        assertEquals(6L, user.get().getId());
        System.out.println("User ID: " + user.get().getId());
        System.out.println("Email: " + user.get().getEmail());
    }

    @Test
    void testFindUserByEmail()
    {
        Optional<User> user =
                repository.findByEmail("admin@gmail.com");
        assertTrue(user.isPresent());
        assertEquals("admin@gmail.com", user.get().getEmail());
        System.out.println("Email: " + user.get().getEmail());
        System.out.println("Role: " + user.get().getRole());
    }

    @Test
    void testFindUserByInvalidEmail()
    {
        Optional<User> user =
                repository.findByEmail("notfound@gmail.com");
        assertFalse(user.isPresent());
    }

    @Test
    void testDatabaseConnection()
    {
        long count = repository.count();
        assertTrue(count >= 0);
        System.out.println("Total Users in Database: " + count);
    }

    @Test
    void testUserDetails()
    {
        Optional<User> user = repository.findById(6L);
        assertTrue(user.isPresent());
        User foundUser = user.get();
        assertNotNull(foundUser.getName());
        assertNotNull(foundUser.getEmail());
        assertNotNull(foundUser.getPassword());
        assertNotNull(foundUser.getContact());
        assertNotNull(foundUser.getRole());
        System.out.println("Name: " + foundUser.getName());
        System.out.println("Email: " + foundUser.getEmail());
        System.out.println("Role: " + foundUser.getRole());
    }

    @Test
    void testUserRole()
    {
        Optional<User> user = repository.findById(10L);
        assertTrue(user.isPresent());
        assertEquals(Role.ADMIN, user.get().getRole());
        System.out.println("Role: " + user.get().getRole());
    }

    @Test
    void testTotalUserCount()
    {
        long count = repository.count();
        assertTrue(count >= 0);
    }


  
}
