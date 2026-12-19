package org.gfg.SplitWiseApp.Group.model;

import jakarta.persistence.*;
import lombok.*;
import org.gfg.SplitWiseApp.User.model.User;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;

@Entity
@Table(name = "group_expense")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ToString
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String name;
    String description;

    @CreationTimestamp
    Date createdAt;

    @ManyToOne
    @JoinColumn(name = "created_by", referencedColumnName = "id")
    User createdBy;

}

