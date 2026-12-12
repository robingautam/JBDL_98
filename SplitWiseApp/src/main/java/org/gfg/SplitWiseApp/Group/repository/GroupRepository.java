package org.gfg.SplitWiseApp.Group.repository;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface GroupRepository extends JpaRepository<Group,Integer> {

    @Query("update Group g set g.name = :name, g.description = :description where g.id = :id")
    @Modifying
    @Transactional
    int updateGroupById(int id, String name, String description);
}
