package hac.project.service;

import hac.project.enums.Role;
import hac.project.model.UserInfo;
import hac.project.repo.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class for managing user-related operations, including registration,
 * validation, and data retrieval from the repository.
 */
@Service
public class UserInfoService {

    @Autowired
    private UserInfoRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Retrieves all users that have the role 'USER'.
     *
     * @return a list of users with the role USER
     */
    public List<UserInfo> getAllUsersRoleUser() {
        return userRepository.findByRole(Role.USER);
    }

    /**
     * Checks if a username already exists in the system.
     *
     * @param userName the username to check
     * @return true if the username exists, false otherwise
     */
    public boolean existsByUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }

    /**
     * Checks if an email already exists in the system.
     *
     * @param email the email address to check
     * @return true if the email exists, false otherwise
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Retrieves a user by their username including favorite recipes.
     *
     * @param userName the username to search for
     * @return the UserInfo object
     * @throws IllegalArgumentException if the user is not found
     */
    public UserInfo findByUserName(String userName) {
        return userRepository.findWithFavoritesByUserName(userName)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username: " + userName));
    }

    /**
     * Alias method for {@link #findByUserName(String)}.
     *
     * @param userName the username to search for
     * @return the UserInfo object
     */
    public UserInfo getByUserName(String userName) {
        return findByUserName(userName);
    }

    /**
     * Saves a user to the repository.
     *
     * @param userInfo the user to save
     * @return true if the user was saved successfully
     */
    public boolean saveUser(UserInfo userInfo) {
        UserInfo saved = userRepository.save(userInfo);
        return saved != null && saved.getId() > 0;
    }

    /**
     * Registers a new user by encoding their password and saving the user.
     *
     * @param userInfo the user to register
     * @return true if registration was successful
     */
    public boolean registerNewUser(UserInfo userInfo) {
        userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
        return saveUser(userInfo);
    }
}
