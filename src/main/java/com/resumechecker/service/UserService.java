package com.resumechecker.service;

import com.resumechecker.dao.UserDAO;
import com.resumechecker.exception.AuthenticationException;
import com.resumechecker.exception.DatabaseException;
import com.resumechecker.exception.ValidationException;
import com.resumechecker.model.User;
import com.resumechecker.util.PasswordUtil;
import com.resumechecker.util.ValidationUtil;

/**
 * Service class for user-related operations
 */
public class UserService {

    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Register a new user
     */
    public User registerUser(String username, String email, String password, String fullName)
            throws ValidationException, DatabaseException {

        // Validate input
        ValidationUtil.validateRegistration(username, email, password, fullName);

        // Check if username already exists
        User existingUser = userDAO.findByUsername(username);
        if (existingUser != null) {
            throw new ValidationException("Username already exists");
        }

        // Check if email already exists
        existingUser = userDAO.findByEmail(email);
        if (existingUser != null) {
            throw new ValidationException("Email already exists");
        }

        // Hash password
        String passwordHash = PasswordUtil.hashPassword(password);

        // Create user
        User user = new User(username, email, passwordHash, fullName);
        return userDAO.createUser(user);
    }

    /**
     * Authenticate user
     */
    public User login(String username, String password)
            throws ValidationException, DatabaseException, AuthenticationException {

        // Validate input
        ValidationUtil.validateLogin(username, password);

        // Authenticate
        return userDAO.authenticate(username, password);
    }

    /**
     * Get user by ID
     */
    public User getUserById(int userId) throws DatabaseException {
        return userDAO.findById(userId);
    }

    /**
     * Update user profile
     */
    public boolean updateUser(User user) throws DatabaseException {
        return userDAO.updateUser(user);
    }
}
