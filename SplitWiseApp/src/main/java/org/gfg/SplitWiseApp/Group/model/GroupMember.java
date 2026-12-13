package org.gfg.SplitWiseApp.Group.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.gfg.SplitWiseApp.User.model.User;

@Entity(name = "group_member")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "group_id", referencedColumnName = "id")
    Group groupId;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    User userId;

}
