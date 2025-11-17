package com.health.repository.Admin;

import com.health.entity.Admin.Admin;
import com.health.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByPhone(String phone);

    boolean existsByPhone(String phone);

    @EntityGraph(attributePaths = "nickname")
    Optional<Admin> findByNickname(String nickname);

    /*通过昵称模糊查询*/
    List<Admin> findByNicknameContainingIgnoreCase(String phone);


    Admin searchUserPasswordByPhone(String keyword);

    Optional<Admin> findByEmail(String email);

}
