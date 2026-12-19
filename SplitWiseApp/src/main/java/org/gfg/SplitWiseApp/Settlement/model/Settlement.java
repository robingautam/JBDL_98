package org.gfg.SplitWiseApp.Settlement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.User.model.User;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "settlement")
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "group_id")
    Group groupId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    User userId;

    double amount;
}
