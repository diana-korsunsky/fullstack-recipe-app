package hac.project.repo;

import hac.project.enums.OrderStatus;
import hac.project.model.Book;
import hac.project.model.Purchase;
import hac.project.model.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    List<Purchase> findAllByUserInfo(UserInfo userInfo);

    List<Purchase> findAllByUserInfo_UserName(String userName);

    long countByStatus(OrderStatus status);
    List<Purchase> findAllByUserInfoOrderByPurchaseTimeDesc(UserInfo userInfo);

    @Query("SELECT COALESCE(MAX(p.orderNumber), 100000) FROM Purchase p")
    Long findMaxOrderNumber();

}



