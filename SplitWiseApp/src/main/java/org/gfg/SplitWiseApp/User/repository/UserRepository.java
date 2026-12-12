package org.gfg.SplitWiseApp.User.repository;

import org.gfg.SplitWiseApp.User.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {

    @Query("update User u set u.name = :name, u.email = :email, u.mobile = :mobile where u.id = :id")
    @Modifying
    @Transactional
    int updateUserById(int id, String name, String email, String mobile);

    User findByEmail(String email);
}
