package hac.project.repo;

import hac.project.enums.Role;
import hac.project.model.UserInfo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserInfoRepository extends JpaRepository<UserInfo, Long> {

    Optional<UserInfo> findByUserName(String userName);

    @EntityGraph(attributePaths = "favoriteRecipes")
    Optional<UserInfo> findWithFavoritesByUserName(String userName);

    List<UserInfo> findByRole(Role role);

    Optional<UserInfo> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUserName(String userName);

    List<UserInfo> findByEnabledFalse();
}
