package org.gfg.SplitWiseApp.User.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Entity
@Data // It will create the getter and setter methods for the fields of the class
@Table(name = "users")
@Builder
@ToString // It will create the toString method for the class
@NoArgsConstructor // This annotation generates a constructor with no parameters
@AllArgsConstructor // This annotation generates a constructor with parameters for all fields
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String name;

    @Column(unique = true) // this annotation will make sure that the email is unique in the database
    String email;

    @Column(unique = true) // this annotation will make sure that the mobile is unique in the database
    String mobile;

    @CreationTimestamp // these are the annotations which will automatically set the createdAt when the entity is created
    Date createdAt;

    @UpdateTimestamp // these are the annotations which will automatically set the updatedAt when the entity is updated
    Date updatedAt;
}
