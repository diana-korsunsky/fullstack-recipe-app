package hac.project.init;

import hac.project.enums.Role;
import hac.project.model.UserInfo;
import hac.project.repo.UserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class StartupListener implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private UserInfoRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (!userRepo.existsByUserName("מנהלים")) {
            UserInfo admin = new UserInfo();
            admin.setUserName("מנהלים");
            admin.setPassword(passwordEncoder.encode("010101"));
            admin.setEmail("admin@site.com");
            admin.setFirstName("סולנג");
            admin.setLastName("מרצה");
            admin.setAddress("המכללה האקדמיית הדסה ירושלים");
            admin.setRole(Role.ADMIN);

            userRepo.save(admin);
            System.out.println(" משתמש מנהלים נוצר בהצלחה.");
        } else {
            System.out.println(" משתמש מנהלים כבר קיים.");
        }
    }
}
