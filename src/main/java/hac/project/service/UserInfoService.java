package hac.project.service;

import hac.project.enums.Role;
import hac.project.model.UserInfo;
import hac.project.repo.UserInfoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class UserInfoService {
    @Autowired
    private UserInfoRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UserInfo> getAllUsers() {
        return userRepository.findAll();
    }
    public List<UserInfo> getAllUsersRoleUser() {
        return userRepository.findByRole(Role.USER);
    }

    public boolean existsByUserName(String userName) {
        return userRepository.existsByUserName(userName);
    }


    public UserInfo findByUserName(String userName) {
        return userRepository.findByUserName(userName).orElseThrow(()->new IllegalArgumentException
                ("invalid username " + userName));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean saveUser(@Valid UserInfo userInfo) {
        userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
        UserInfo saved = userRepository.save(userInfo);
        return saved != null && saved.getId() > 0;
    }

    public UserInfo findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Invalid user Id:" + id));
    }

    public UserInfo findByUsername(String userName) {
        return userRepository.findByUserName(userName)
                .orElseThrow(() -> new IllegalArgumentException("לא נמצא המשתמש המבוקש "));
    }

    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
        // if user is not found, it will throw an exception
    }

    public  boolean isAdmin(Long id) {
       UserInfo user= findUserById( id);
      return (user.getRole() == Role.ADMIN);
    }
    public UserInfo getByUserName(String userName) {
        return userRepository.findByUserName(userName)
                .orElseThrow(() -> new IllegalArgumentException("משתמש לא נמצא: " + userName));
    }

}
