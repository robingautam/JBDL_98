package org.gfg.SplitWiseApp.Settlement.repository;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Settlement.model.Settlement;
import org.gfg.SplitWiseApp.User.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Integer> {

    List<Settlement> findByUserIdAndGroupId(User userId, Group groupId);

    List<Settlement> findByGroupId(Group groupId);

    List<Settlement> findByUserId(User userId);
}
