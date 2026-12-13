package org.gfg.SplitWiseApp.Group.repository;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.model.GroupMember;
import org.gfg.SplitWiseApp.User.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember,Integer> {

    List<GroupMember> findUsersByGroupId(Group groupId);


    List<GroupMember> findGroupsByUserId(User userId);


    @Query("delete from group_member gm where gm.groupId = :groupId and gm.userId = :userId")
    @Transactional
    @Modifying
    int deleteGroupByGroupIdAndUserId(Group groupId, User userId);
}
