package services;

import config.DBConnection;
import entity.UserAccount;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthenticationService {
    private UserAccount userAccount;

    public AuthenticationService() {
    }

    public AuthenticationService(UserAccount userAccount) {
        this.userAccount = userAccount;
    }

    public UserAccount login(String username, String password) throws AuthenticationException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Enter your username and password.");
        }
        String sql = "SELECT BIN_TO_UUID(userId) AS userId, username, passwordHash, role, "
                   + "BIN_TO_UUID(studentNo) AS studentNo, BIN_TO_UUID(staffId) AS staffId, "
                   + "mustChangePassword, isActive FROM UserAccount WHERE username = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new AuthenticationException("Invalid username or password.");
                }
                UserAccount account = new UserAccount(
                        resultSet.getString("userId"),
                        resultSet.getString("username"),
                        resultSet.getString("passwordHash"),
                        resultSet.getString("role"),
                        resultSet.getString("studentNo"),
                        resultSet.getString("staffId"),
                        resultSet.getBoolean("mustChangePassword"),
                        resultSet.getBoolean("isActive"));
                if (!verifyPassword(account, password)) {
                    throw new AuthenticationException("Invalid username or password.");
                }
                if (!account.isActive()) {
                    throw new AuthenticationException("This account has been deactivated. Contact the administrator.");
                }
                userAccount = account;
                try {
                    checkUserRole();
                } catch (AuthenticationException e) {
                    userAccount = null;
                    throw e;
                }
                return account;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new AuthenticationException("Could not reach the database: " + e.getMessage(), e);
        }
    }

    public void logout() {
        userAccount = null;
    }

    public boolean verifyPassword(UserAccount account, String password) {
        return account != null && account.authenticateUser(password);
    }

    public String checkUserRole() throws AuthenticationException {
        if (userAccount == null) {
            throw new AuthenticationException("No user is logged in.");
        }
        String role = userAccount.getRole();
        if (!"ADMIN".equals(role) && !"HOD".equals(role) && !"STAFF".equals(role) && !"STUDENT".equals(role)) {
            throw new AuthenticationException("This account has an unknown role. Contact the administrator.");
        }
        return role;
    }

    public boolean requirePasswordChange() {
        return userAccount != null && userAccount.isMustChangePassword();
    }

    public void changePassword(String oldPassword, String newPassword) throws AuthenticationException {
        if (userAccount == null) {
            throw new AuthenticationException("No user is logged in.");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new AuthenticationException("Enter your current password.");
        }
        if (newPassword == null || newPassword.length() < 8
                || newPassword.chars().noneMatch(Character::isLetter)
                || newPassword.chars().noneMatch(Character::isDigit)) {
            throw new AuthenticationException("The new password must be at least 8 characters with letters and numbers.");
        }
        if (!userAccount.authenticateUser(oldPassword)) {
            throw new AuthenticationException("Your current password is incorrect.");
        }
        if (userAccount.authenticateUser(newPassword)) {
            throw new AuthenticationException("The new password must be different from the current one.");
        }

        String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(10));
        String sql = "UPDATE UserAccount SET passwordHash = ?, mustChangePassword = FALSE "
                   + "WHERE userId = UUID_TO_BIN(?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newHash);
            statement.setString(2, userAccount.getUserId());
            if (statement.executeUpdate() == 0) {
                throw new AuthenticationException("Account not found.");
            }
            userAccount.changePassword(newHash);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new AuthenticationException("Could not reach the database: " + e.getMessage(), e);
        }
    }
}